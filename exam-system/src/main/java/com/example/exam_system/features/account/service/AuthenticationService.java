package com.example.exam_system.features.account.service;

import com.example.exam_system.common.enums.Role;
import com.example.exam_system.common.utils.mail.MailFuncation;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.dto.request.*;
import com.example.exam_system.features.account.dto.response.*;
import com.example.exam_system.features.account.entity.*;
import com.example.exam_system.features.account.mapper.AuthenticationMapping;
import com.example.exam_system.features.account.mapper.MailMapping;
import com.example.exam_system.features.account.repository.InvalidateTokenRepository;
import com.example.exam_system.features.account.repository.OTPVerifierRepository;
import com.example.exam_system.features.account.repository.RoleRepository;
import com.example.exam_system.features.account.repository.UserRepository;
import com.example.exam_system.features.account.repository.httpclient.OutBoundIdentityClient;
import com.example.exam_system.features.account.repository.httpclient.OutBoundUserClient;
import com.example.exam_system.features.account.service.helper.TokenHelper;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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

    @Value("${oauth2.client_id}")
    private String CLIENT_ID;
    @Value("${oauth2.client_secret}")
    private String CLIENT_SECRET;
    @Value("${oauth2.allowed-redirect-urls}")
    private String REDIRECT_URLS;
    @Value("${oauth2.grant_type}")
    private String GRANT_TYPE;

    private final MailFuncation mailFuncation;
    private final InvalidateTokenRepository invalidateTokenRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final OTPVerifierRepository otpVerifierRepository;
    private final AuthenticationMapping authenticationMapping;
    private final MailMapping mailMapping;
    private final OutBoundIdentityClient outBoundIdentityClient;
    private final OutBoundUserClient outBoundUserClient;
    private final TokenHelper helper;

    @Transactional(rollbackFor = Exception.class)
    public LoginResponse login(LoginRequest request) {
        // Kiểm tra email và password
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow(()
                -> new AppException(ErrorCode.USERNAME_PASSWORD_NOT_FOUND));

        boolean password = passwordEncoder.matches(request.getPassword(), user.getPassword());
        if (!password) {
            throw new AppException(ErrorCode.USERNAME_PASSWORD_NOT_FOUND);
        }

        // Kiểm tra sau password để không lộ trạng thái tài khoản cho người không biết mật khẩu
        checkAccountActive(user);

        // Login thành công tạo token
        return LoginResponse.builder()
                .token(helper.createToken(user))
                .role(getRole(user))
                .authenticated(true)
                .build();
    }

    @Transactional(rollbackFor = Exception.class)
    public LoginResponse outBoundAuthenticated(OAuth2LoginRequest request) {
        OutBoundUserResponse userInfo = outBoundUserResponse(request.getCode(), request.getCodeVerifier());

        // Kiểm tra email verify
        if (!Boolean.TRUE.equals(userInfo.getVerifiedEmail())
                || userInfo.getId() == null || userInfo.getEmail() == null) {
            throw new AppException(ErrorCode.GOOGLE_EMAIL_NOT_VERIFIED);
        }

        // Tìm user theo email đã verify
        User user = userRepository.findByEmail(userInfo.getEmail())
                .orElseGet(() -> createGoogleUser(userInfo));

        // Tài khoản bị khóa khóa
        checkAccountActive(user);

        return LoginResponse.builder()
                .token(helper.createToken(user))
                .role(getRole(user))
                .authenticated(true)
                .build();
    }

    // Tạo tài khoản mới cho user đăng nhập Google lần đầu
    private User createGoogleUser(OutBoundUserResponse userInfo) {
        List<com.example.exam_system.features.account.entity.Role> role = roleRepository.findAllById(List.of(Role.STUDENT.name()));
        User newUser = User.builder()
                .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                .fullName(userInfo.getName())
                .email(userInfo.getEmail())
                .roles(new HashSet<>(role))
                .createdAt(new Date())
                .status(true)
                .build();
        return userRepository.save(newUser);
    }

    public OutBoundUserResponse outBoundUserResponse(String code, String codeVerifier) {
        ExchangeTokenRequest re = ExchangeTokenRequest.builder()
                .code(code)
                .clientId(CLIENT_ID)
                .clientSecret(CLIENT_SECRET)
                .redirectUri(REDIRECT_URLS.trim())
                .grantType(GRANT_TYPE.trim())
                .codeVerifier(codeVerifier)
                .build();
        try {
            // đổi code lấy access_token
            ExchangeTokenResponse response = outBoundIdentityClient.exchangeToken(re);
            // dùng access_token lấy thông tin user
            return outBoundUserClient.getUserInfo("json", response.getAccessToken());
        } catch (FeignException e) {
            log.warn("Google OAuth2 từ chối yêu cầu đăng nhập, HTTP status: {}", e.status());
            throw new AppException(ErrorCode.GOOGLE_LOGIN_FAILED);
        }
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

    @Transactional(rollbackFor = Exception.class)
    public RegisterResponse register(RegisterRequest request) {
        boolean existingUser = userRepository.existsByEmail(request.getEmail());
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
        SignedJWT signedJWT = helper.verifyToken(request.getToken());
        try {
            Instant expirationTime = signedJWT.getJWTClaimsSet().getExpirationTime().toInstant();
            Instant maxTimeRefresh = expirationTime.plusMillis(timeRefresh);

            String email = signedJWT.getJWTClaimsSet().getSubject();
            User user = userRepository.findByEmail(email).orElseThrow(()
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
                    .token(helper.createToken(user))
                    .build();
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void logoutToken(IntrospectRequest request) {
        // Kiểm tra token cấp từ Server (đã kiểm tra ở verifyToken)
        // Kiểm tra blacklist (đã kiểm tra ở verifyToken)
        SignedJWT signedJWT = helper.verifyToken(request.getToken());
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

    public String generateOTP() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            int digit = random.nextInt(10);
            sb.append(digit);
        }
        return sb.toString();
    }

    public User userInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken
                || !authentication.isAuthenticated()) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        String email = authentication.getName();
        try {
            // Kiểm tra account có được phép đăng nhập không
            return userRepository.findByIdAndStatus(email)
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        } catch (NumberFormatException e) {
            log.error("Invalid user ID in authentication token: {}", email);
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
    }

    public User adminInfo(){
        return userRepository.getAdminAccount()
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    }
}
