package com.example.exam_system.features.account.service;

import com.example.exam_system.common.enums.Role;
import com.example.exam_system.common.utils.mail.MailFuncation;
import com.example.exam_system.common.utils.mail.impl.MailService;
import com.example.exam_system.configuration.exception.AppException;
import com.example.exam_system.configuration.exception.ErrorCode;
import com.example.exam_system.features.account.dto.request.*;
import com.example.exam_system.features.account.dto.response.*;
import com.example.exam_system.features.account.entity.*;
import com.example.exam_system.features.account.mapper.AuthenticationMapping;
import com.example.exam_system.features.account.mapper.MailMapping;
import com.example.exam_system.features.account.repository.InvalidateTokenRepository;
import com.example.exam_system.features.account.repository.OTPVerifierRepository;
import com.example.exam_system.features.account.repository.RoleRepository;
import com.example.exam_system.features.account.repository.UserRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    @Value("${jwt.sign-key}")
    private String SIGN_KEY;

    @Value("${jwt.time-refresh}")
    private long timeRefresh;

    @Value("${jwt.time-expiration}")
    private long expirationTime;


    private final MailFuncation mailFuncation;
    private final InvalidateTokenRepository invalidateTokenRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final OTPVerifierRepository otpVerifierRepository;
    private final AuthenticationMapping authenticationMapping;
    private final MailMapping mailMapping;


    @Transactional(rollbackFor = Exception.class)
    public LoginResponse login(LoginRequest request) {
        // Kiểm tra user name và password

        User user = userRepository.findByUserName(request.getUserName()).orElseThrow(()
                -> new AppException(ErrorCode.USERNAME_PASSWORD_NOT_FOUND));

        boolean password = passwordEncoder.matches(request.getPassword(), user.getPassword());
        if (!password) {
            throw new AppException(ErrorCode.USERNAME_PASSWORD_NOT_FOUND);
        }

        // Kiểm tra sau password để không lộ trạng thái tài khoản cho người không biết mật khẩu
        checkAccountActive(user);

        // Login thành công tạo token
        return LoginResponse.builder()
                .token(createToken(user))
                .role(getRole(user))
                .authenticated(true)
                .build();
    }

    // Tài khoản bị khóa (status = false) không được đăng nhập / refresh token / khôi phục mật khẩu
    private void checkAccountActive(User user) {
        if (!user.isStatus()) {
            throw new AppException(ErrorCode.ACCOUNT_LOCKED);
        }
    }

    public List<String> getRole(User user) {
        Set<com.example.exam_system.features.account.entity.Role> role = user.getRoles();
        List<String> ro = new ArrayList<>();
        for (com.example.exam_system.features.account.entity.Role r : role) {
            ro.add(r.getName());
        }
        return ro;
    }

    // Tạo Token: header: chứa thuật toán kí(HS256)
    //            payload: chứa thông tin (người dùng, thời gian tạo - hạn token)
    //            signature: chữ kí số tạo từ header + payload + secret key
    private String createToken(User user) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS256);
        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject(user.getUserName())
                .issuer("https://www.exam-system.com")
                .issueTime(new Date(System.currentTimeMillis()))
                .expirationTime(new Date(System.currentTimeMillis() + expirationTime))
                .jwtID(UUID.randomUUID().toString())
                .claim("authorities", getRoleAndPermission(user))
                .build();
        Payload payload = new Payload(claimsSet.toJSONObject());
        JWSObject jwsObject = new JWSObject(header, payload);
        try {
            jwsObject.sign(new MACSigner(SIGN_KEY));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            throw new RuntimeException(e);
        }
    }

    public String getRoleAndPermission(User user) {
        StringJoiner joiner = new StringJoiner(" ");
        Set<com.example.exam_system.features.account.entity.Role> roles = user.getRoles();
        for (com.example.exam_system.features.account.entity.Role r : roles) {
            joiner.add("ROLE_" + r.getName());
            Set<Permission> permissions = r.getPermissions();
            for (Permission p : permissions) {
                joiner.add(p.getName());
            }
        }
        return joiner.toString();
    }

    @Transactional(rollbackFor = Exception.class)
    public RegisterResponse register(RegisterRequest request) {
        boolean existingUser = userRepository.existsByUserName(request.getUserName());
        if (existingUser) {
            throw new AppException(ErrorCode.USER_ALREADY_EXISTS);
        }

        // Kiểm tra confirmPassword
        String password = request.getPassword();
        String confirmPassword = request.getConfirmPassword();
        if (!password.equals(confirmPassword)) {
            throw new AppException(ErrorCode.CONFIRM_PASSWORD);
        }
        User user = authenticationMapping.toUser(request);
        user.setCreatedAt(new Date());
        // Set Role
        List<com.example.exam_system.features.account.entity.Role> role = roleRepository.findAllById(List.of(Role.STUDENT.name()));
        user.setRoles(new HashSet<>(role));
        user.setStatus(true);

        // Set Password
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);
        return authenticationMapping.toAuthenticationResponse(user);
    }

    @Transactional(rollbackFor = Exception.class)
    public MailResponse sendOtpToMail(MailRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.MAIL_NOT_FOUND));
        checkAccountActive(user);
        // Gửi Mail
        String optVerifier = generateOTP();
        SimpleMailMessage send = mailFuncation.sendMessage(
                "Mã OTP khôi phục tài khoản",
                "Mã kích hoạt tài khoản: " + optVerifier,
                request.getEmail());

        OTPVerifier verifier = OTPVerifier.builder()
                .otp(optVerifier)
                .expiredAt(LocalDateTime.now().plusMinutes(3))
                .user(user)
                .build();
        otpVerifierRepository.save(verifier);
        return mailMapping.toMailResponse(send);
    }


    @Transactional(rollbackFor = Exception.class)
    public OTPResponse verifiedMailAndOTP(OTPRequest request) {
        OTPVerifier verifier = otpVerifierRepository.findByMailAndOtp(request.getEmail(), request.getOtp())
                .orElseThrow(() -> new AppException(ErrorCode.OTP_INVALID));

        // Thêm cơ chế OTP không quá 1 phút
        LocalDateTime expirationTime = verifier.getExpiredAt();
        if (LocalDateTime.now().isAfter(expirationTime)) {
            throw new AppException(ErrorCode.OTP_EXPIRATION_TIME);
        }

        // Xác thực thành công xóa OTP cũ
        otpVerifierRepository.delete(verifier);
        return OTPResponse.builder()
                .verified(true)
                .build();
    }


    @Transactional(rollbackFor = Exception.class)
    public void changePassword(ChangePasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.MAIL_NOT_FOUND));
        checkAccountActive(user);

        // Kiểm tra confirmPassword
        String password = request.getPassword();
        String confirmPassword = request.getConfirmPassword();
        if (!password.equals(confirmPassword)) {
            throw new AppException(ErrorCode.CONFIRM_PASSWORD);
        }
        user.setPassword(passwordEncoder.encode(password));
    }


    @Transactional(rollbackFor = Exception.class)
    public IntrospectResponse refreshToken(IntrospectRequest request) {
        // Kiểm tra token cấp từ Server (đã kiểm tra ở verifyToken)
        // Kiểm tra blacklist (đã kiểm tra ở verifyToken)
        // Kiểm tra hạn refresh
        SignedJWT signedJWT = verifyToken(request.getToken());
        try {
            Instant expirationTime = signedJWT.getJWTClaimsSet().getExpirationTime().toInstant();
            Instant maxTimeRefresh = expirationTime.plusMillis(timeRefresh);

            String userName = signedJWT.getJWTClaimsSet().getSubject();
            User user = userRepository.findByUserName(userName).orElseThrow(()
                    -> new AppException(ErrorCode.USER_NOT_FOUND));

            // Tài khoản bị khóa không được cấp token mới
            checkAccountActive(user);

            // Chỉ refresh: nếu time hiện tại < (hạn token + thời gian tối đa refresh)
            if (Instant.now().isAfter(maxTimeRefresh)) {
                throw new AppException(ErrorCode.UNAUTHORIZED);
            }

            // Lưu token cũ vào BlackList
            String jwtID = signedJWT.getJWTClaimsSet().getJWTID();
            InvalidateToken token = InvalidateToken.builder()
                    .id(jwtID)
                    .expirationTime(maxTimeRefresh)
                    .build();
            invalidateTokenRepository.save(token);

            return IntrospectResponse.builder()
                    .token(createToken(user))
                    .build();
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void logoutToken(IntrospectRequest request) {
        // Kiểm tra token cấp từ Server (đã kiểm tra ở verifyToken)
        // Kiểm tra blacklist (đã kiểm tra ở verifyToken)
        SignedJWT signedJWT = verifyToken(request.getToken());
        try {
            Instant expirationTime = signedJWT.getJWTClaimsSet().getExpirationTime().toInstant();
            String jwtID = signedJWT.getJWTClaimsSet().getJWTID();
            InvalidateToken token = InvalidateToken.builder()
                    .id(jwtID)
                    .expirationTime(expirationTime.plusMillis(timeRefresh))
                    .build();
            invalidateTokenRepository.save(token);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    private SignedJWT verifyToken(String token) {
        try {
            JWSVerifier jwsVerifier = new MACVerifier(SIGN_KEY.getBytes());
            SignedJWT signedJWT = SignedJWT.parse(token);

            String jwtID = signedJWT.getJWTClaimsSet().getJWTID();
            Instant expirationTime = signedJWT.getJWTClaimsSet().getExpirationTime().toInstant();

            if (jwtID == null || expirationTime == null) {
                throw new AppException(ErrorCode.TOKEN_INVALID);
            }
            // Kiểm tra chữ kí
            boolean verifier = signedJWT.verify(jwsVerifier);
            // Kiểm tra blacklist
            if (!verifier || invalidateTokenRepository.existsById(jwtID)) {
                throw new AppException(ErrorCode.UNAUTHORIZED);
            }
            return signedJWT;
        } catch (ParseException | JOSEException e) {
            throw new RuntimeException(e);
        }
    }

    public String generateOTP() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            int digit = random.nextInt(10);
            sb.append(digit);
        }
        return sb.toString();
    }
}
