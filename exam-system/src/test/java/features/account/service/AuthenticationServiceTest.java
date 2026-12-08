package features.account.service;

import com.example.exam_system.common.utils.mail.MailFuncation;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.dto.request.*;
import com.example.exam_system.features.account.dto.response.*;
import com.example.exam_system.features.account.entity.InvalidateToken;
import com.example.exam_system.features.account.entity.OTPVerifier;
import com.example.exam_system.features.account.entity.Role;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.mapper.AuthenticationMapping;
import com.example.exam_system.features.account.mapper.MailMapping;
import com.example.exam_system.features.account.repository.InvalidateTokenRepository;
import com.example.exam_system.features.account.repository.OTPVerifierRepository;
import com.example.exam_system.features.account.repository.RoleRepository;
import com.example.exam_system.features.account.repository.UserRepository;
import com.example.exam_system.features.account.repository.httpclient.OutBoundIdentityClient;
import com.example.exam_system.features.account.repository.httpclient.OutBoundUserClient;
import com.example.exam_system.features.account.service.AuthenticationService;
import com.example.exam_system.features.account.service.helper.TokenHelper;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import feign.FeignException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit test thuần Mockito cho AuthenticationService (không khởi động Spring context, không cần DB).
 * Tập trung vào các luồng quan trọng: đăng nhập, đăng nhập Google, đăng ký, OTP, đổi mật khẩu, refresh/logout token.
 */
@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    private static final String EMAIL = "student@gmail.com";
    private static final long TIME_REFRESH = 60_000L; // 1 phút

    @Mock private MailFuncation mailFuncation;
    @Mock private InvalidateTokenRepository invalidateTokenRepository;
    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private OTPVerifierRepository otpVerifierRepository;
    @Mock private AuthenticationMapping authenticationMapping;
    @Mock private MailMapping mailMapping;
    @Mock private OutBoundIdentityClient outBoundIdentityClient;
    @Mock private OutBoundUserClient outBoundUserClient;
    @Mock private TokenHelper helper;

    @InjectMocks
    private AuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        // Các field @Value không được Mockito inject nên phải set bằng reflection
        ReflectionTestUtils.setField(authenticationService, "timeRefresh", TIME_REFRESH);
        ReflectionTestUtils.setField(authenticationService, "CLIENT_ID", "client-id");
        ReflectionTestUtils.setField(authenticationService, "CLIENT_SECRET", "client-secret");
        ReflectionTestUtils.setField(authenticationService, "REDIRECT_URLS", " http://localhost:3000/callback ");
        ReflectionTestUtils.setField(authenticationService, "GRANT_TYPE", " authorization_code ");
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // ===== Helper tạo dữ liệu =====
    private Role role(String name) {
        Role role = new Role();
        role.setName(name);
        return role;
    }

    private User user(boolean status) {
        return User.builder()
                .id(UUID.randomUUID())
                .email(EMAIL)
                .password("encodedPassword")
                .status(status)
                .roles(new HashSet<>(Set.of(role("STUDENT"))))
                .build();
    }

    // Tạo JWT (không cần ký vì helper.verifyToken đã được mock)
    private SignedJWT signedJwt(String jwtId, Instant expiration) {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(EMAIL)
                .jwtID(jwtId)
                .expirationTime(Date.from(expiration))
                .build();
        return new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
    }

    // ===================================================================
    @Nested
    class Login {

        @Test
        void login_validCredentials_returnsTokenAndRoles() {
            User user = user(true);
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
            when(passwordEncoder.matches("Password@123", "encodedPassword")).thenReturn(true);
            when(helper.createToken(user)).thenReturn("jwt-token");

            LoginResponse response = authenticationService.login(new LoginRequest(EMAIL, "Password@123"));

            assertThat(response.getToken()).isEqualTo("jwt-token");
            assertThat(response.getRole()).containsExactly("STUDENT");
            assertThat(response.isAuthenticated()).isTrue();
        }

        @Test
        void login_emailNotFound_throwsUsernamePasswordNotFound() {
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

            AppException ex = assertThrows(AppException.class,
                    () -> authenticationService.login(new LoginRequest(EMAIL, "Password@123")));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.USERNAME_PASSWORD_NOT_FOUND);
        }

        @Test
        void login_wrongPassword_throwsUsernamePasswordNotFound() {
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(true)));
            when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

            AppException ex = assertThrows(AppException.class,
                    () -> authenticationService.login(new LoginRequest(EMAIL, "WrongPass@1")));

            // Sai mật khẩu trả cùng mã lỗi với sai email để không lộ email tồn tại
            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.USERNAME_PASSWORD_NOT_FOUND);
            verify(helper, never()).createToken(any());
        }

        @Test
        void login_lockedAccount_throwsAccountLocked() {
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(false)));
            when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

            AppException ex = assertThrows(AppException.class,
                    () -> authenticationService.login(new LoginRequest(EMAIL, "Password@123")));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.ACCOUNT_LOCKED);
            verify(helper, never()).createToken(any());
        }
    }

    // ===================================================================
    @Nested
    class OAuth2Login {

        private final OAuth2LoginRequest request = new OAuth2LoginRequest("google-code", "verifier");

        private void mockGoogleReturns(OutBoundUserResponse userInfo) {
            when(outBoundIdentityClient.exchangeToken(any(ExchangeTokenRequest.class)))
                    .thenReturn(ExchangeTokenResponse.builder().accessToken("access-token").build());
            when(outBoundUserClient.getUserInfo("json", "access-token")).thenReturn(userInfo);
        }

        @Test
        void outBoundAuthenticated_firstLogin_createsStudentAccount() {
            mockGoogleReturns(OutBoundUserResponse.builder()
                    .id("google-sub").email(EMAIL).name("Lê Trung Đức").verifiedEmail(true).build());
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());
            when(roleRepository.findAllById(List.of("STUDENT"))).thenReturn(List.of(role("STUDENT")));
            when(passwordEncoder.encode(anyString())).thenReturn("randomEncoded");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
            when(helper.createToken(any(User.class))).thenReturn("jwt-token");

            LoginResponse response = authenticationService.outBoundAuthenticated(request);

            ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
            verify(userRepository).save(captor.capture());
            User saved = captor.getValue();
            assertThat(saved.getEmail()).isEqualTo(EMAIL);
            assertThat(saved.getFullName()).isEqualTo("Lê Trung Đức");
            assertThat(saved.isStatus()).isTrue();
            assertThat(response.getToken()).isEqualTo("jwt-token");
            assertThat(response.getRole()).containsExactly("STUDENT");
        }

        @Test
        void outBoundAuthenticated_existingUser_doesNotCreateNewAccount() {
            mockGoogleReturns(OutBoundUserResponse.builder()
                    .id("google-sub").email(EMAIL).verifiedEmail(true).build());
            User existing = user(true);
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(existing));
            when(helper.createToken(existing)).thenReturn("jwt-token");

            authenticationService.outBoundAuthenticated(request);

            verify(userRepository, never()).save(any());
        }

        @Test
        void outBoundAuthenticated_emailNotVerified_throws() {
            mockGoogleReturns(OutBoundUserResponse.builder()
                    .id("google-sub").email(EMAIL).verifiedEmail(false).build());

            AppException ex = assertThrows(AppException.class,
                    () -> authenticationService.outBoundAuthenticated(request));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.GOOGLE_EMAIL_NOT_VERIFIED);
            verify(userRepository, never()).findByEmail(anyString());
        }

        @Test
        void outBoundAuthenticated_lockedAccount_throwsAccountLocked() {
            mockGoogleReturns(OutBoundUserResponse.builder()
                    .id("google-sub").email(EMAIL).verifiedEmail(true).build());
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(false)));

            AppException ex = assertThrows(AppException.class,
                    () -> authenticationService.outBoundAuthenticated(request));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.ACCOUNT_LOCKED);
        }

        @Test
        void outBoundUserResponse_googleRejects_throwsGoogleLoginFailed() {
            when(outBoundIdentityClient.exchangeToken(any(ExchangeTokenRequest.class)))
                    .thenThrow(mock(FeignException.class));

            AppException ex = assertThrows(AppException.class,
                    () -> authenticationService.outBoundUserResponse("bad-code", "verifier"));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.GOOGLE_LOGIN_FAILED);
        }

        @Test
        void outBoundUserResponse_trimsRedirectUriAndGrantType() {
            when(outBoundIdentityClient.exchangeToken(any(ExchangeTokenRequest.class)))
                    .thenReturn(ExchangeTokenResponse.builder().accessToken("access-token").build());

            authenticationService.outBoundUserResponse("code", "verifier");

            ArgumentCaptor<ExchangeTokenRequest> captor = ArgumentCaptor.forClass(ExchangeTokenRequest.class);
            verify(outBoundIdentityClient).exchangeToken(captor.capture());
            assertThat(captor.getValue().getRedirectUri()).isEqualTo("http://localhost:3000/callback");
            assertThat(captor.getValue().getGrantType()).isEqualTo("authorization_code");
            assertThat(captor.getValue().getCodeVerifier()).isEqualTo("verifier");
        }
    }

    // ===================================================================
    @Nested
    class Register {

        @Test
        void register_valid_savesStudentWithEncodedPassword() {
            RegisterRequest request = new RegisterRequest("Đức", EMAIL, "Password@123", "Password@123");
            User mapped = new User();
            when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
            when(authenticationMapping.toUser(request)).thenReturn(mapped);
            when(roleRepository.findAllById(List.of("STUDENT"))).thenReturn(List.of(role("STUDENT")));
            when(passwordEncoder.encode("Password@123")).thenReturn("encoded");

            authenticationService.register(request);

            verify(userRepository).save(mapped);
            assertThat(mapped.getPassword()).isEqualTo("encoded");
            assertThat(mapped.isStatus()).isTrue();
            assertThat(mapped.getCreatedAt()).isNotNull();
            assertThat(mapped.getRoles()).extracting(Role::getName).containsExactly("STUDENT");
        }

        @Test
        void register_emailExists_throwsUserAlreadyExists() {
            when(userRepository.existsByEmail(EMAIL)).thenReturn(true);

            AppException ex = assertThrows(AppException.class, () -> authenticationService.register(
                    new RegisterRequest("Đức", EMAIL, "Password@123", "Password@123")));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.USER_ALREADY_EXISTS);
            verify(userRepository, never()).save(any());
        }

        @Test
        void register_confirmPasswordMismatch_throwsConfirmPassword() {
            when(userRepository.existsByEmail(EMAIL)).thenReturn(false);

            AppException ex = assertThrows(AppException.class, () -> authenticationService.register(
                    new RegisterRequest("Đức", EMAIL, "Password@123", "Other@123")));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.CONFIRM_PASSWORD);
            verify(userRepository, never()).save(any());
        }
    }

    // ===================================================================
    @Nested
    class ForgotPassword {

        @Test
        void sendOtpToMail_valid_savesOtpExpiringIn3Minutes() {
            User user = user(true);
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
            when(mailFuncation.sendMessage(anyString(), anyString(), eq(EMAIL))).thenReturn(new SimpleMailMessage());

            authenticationService.sendOtpToMail(new MailRequest(EMAIL));

            ArgumentCaptor<OTPVerifier> captor = ArgumentCaptor.forClass(OTPVerifier.class);
            verify(otpVerifierRepository).save(captor.capture());
            OTPVerifier saved = captor.getValue();
            assertThat(saved.getOtp()).matches("\\d{6}");
            assertThat(saved.getUser()).isSameAs(user);
            assertThat(saved.getExpiredAt())
                    .isAfter(LocalDateTime.now().plusMinutes(2))
                    .isBefore(LocalDateTime.now().plusMinutes(4));
        }

        @Test
        void sendOtpToMail_lockedAccount_doesNotSendMail() {
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(false)));

            AppException ex = assertThrows(AppException.class,
                    () -> authenticationService.sendOtpToMail(new MailRequest(EMAIL)));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.ACCOUNT_LOCKED);
            verifyNoInteractions(mailFuncation, otpVerifierRepository);
        }

        @Test
        void verifiedMailAndOTP_valid_deletesOtp() {
            OTPVerifier verifier = OTPVerifier.builder()
                    .otp("123456").expiredAt(LocalDateTime.now().plusMinutes(2)).build();
            when(otpVerifierRepository.findByMailAndOtp(EMAIL, "123456")).thenReturn(Optional.of(verifier));

            OTPResponse response = authenticationService.verifiedMailAndOTP(new OTPRequest(EMAIL, "123456"));

            assertThat(response.isVerified()).isTrue();
            verify(otpVerifierRepository).delete(verifier);
        }

        @Test
        void verifiedMailAndOTP_wrongOtp_throwsOtpInvalid() {
            when(otpVerifierRepository.findByMailAndOtp(EMAIL, "000000")).thenReturn(Optional.empty());

            AppException ex = assertThrows(AppException.class,
                    () -> authenticationService.verifiedMailAndOTP(new OTPRequest(EMAIL, "000000")));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.OTP_INVALID);
        }

        @Test
        void verifiedMailAndOTP_expiredOtp_throwsAndKeepsOtp() {
            OTPVerifier verifier = OTPVerifier.builder()
                    .otp("123456").expiredAt(LocalDateTime.now().minusSeconds(1)).build();
            when(otpVerifierRepository.findByMailAndOtp(EMAIL, "123456")).thenReturn(Optional.of(verifier));

            AppException ex = assertThrows(AppException.class,
                    () -> authenticationService.verifiedMailAndOTP(new OTPRequest(EMAIL, "123456")));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.OTP_EXPIRATION_TIME);
            verify(otpVerifierRepository, never()).delete(any());
        }

        @Test
        void changePassword_valid_encodesNewPassword() {
            User user = user(true);
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
            when(passwordEncoder.encode("NewPass@123")).thenReturn("newEncoded");

            authenticationService.changePassword(new ChangePasswordRequest(EMAIL, "NewPass@123", "NewPass@123"));

            assertThat(user.getPassword()).isEqualTo("newEncoded");
        }

        @Test
        void changePassword_confirmMismatch_keepsOldPassword() {
            User user = user(true);
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

            AppException ex = assertThrows(AppException.class, () -> authenticationService.changePassword(
                    new ChangePasswordRequest(EMAIL, "NewPass@123", "Other@123")));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.CONFIRM_PASSWORD);
            assertThat(user.getPassword()).isEqualTo("encodedPassword");
        }
    }

    // ===================================================================
    @Nested
    class TokenLifecycle {

        @Test
        void refreshToken_withinRefreshWindow_blacklistsOldTokenAndReturnsNew() {
            Instant exp = Instant.now().minusSeconds(10); // token vừa hết hạn, vẫn trong 1 phút refresh
            User user = user(true);
            when(helper.verifyToken("old-token")).thenReturn(signedJwt("old-jti", exp));
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
            when(helper.createToken(user)).thenReturn("new-token");

            IntrospectResponse response = authenticationService.refreshToken(new IntrospectRequest("old-token"));

            assertThat(response.getToken()).isEqualTo("new-token");
            ArgumentCaptor<InvalidateToken> captor = ArgumentCaptor.forClass(InvalidateToken.class);
            verify(invalidateTokenRepository).save(captor.capture());
            assertThat(captor.getValue().getId()).isEqualTo("old-jti");
        }

        @Test
        void refreshToken_afterRefreshWindow_throwsUnauthorized() {
            Instant exp = Instant.now().minusMillis(TIME_REFRESH + 5_000); // quá hạn refresh
            when(helper.verifyToken("old-token")).thenReturn(signedJwt("old-jti", exp));
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(true)));

            AppException ex = assertThrows(AppException.class,
                    () -> authenticationService.refreshToken(new IntrospectRequest("old-token")));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.UNAUTHORIZED);
            verify(invalidateTokenRepository, never()).save(any());
            verify(helper, never()).createToken(any());
        }

        @Test
        void refreshToken_lockedAccount_throwsAccountLocked() {
            when(helper.verifyToken("old-token")).thenReturn(signedJwt("old-jti", Instant.now()));
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user(false)));

            AppException ex = assertThrows(AppException.class,
                    () -> authenticationService.refreshToken(new IntrospectRequest("old-token")));

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.ACCOUNT_LOCKED);
            verify(invalidateTokenRepository, never()).save(any());
        }

        @Test
        void logoutToken_savesJtiToBlacklistUntilRefreshWindowEnds() {
            Instant exp = Instant.now().plusSeconds(3600);
            when(helper.verifyToken("token")).thenReturn(signedJwt("jti-1", exp));

            authenticationService.logoutToken(new IntrospectRequest("token"));

            ArgumentCaptor<InvalidateToken> captor = ArgumentCaptor.forClass(InvalidateToken.class);
            verify(invalidateTokenRepository).save(captor.capture());
            assertThat(captor.getValue().getId()).isEqualTo("jti-1");
            // JWT lưu thời gian theo giây nên so sánh ở mức giây
            assertThat(captor.getValue().getExpirationTime().getEpochSecond())
                    .isEqualTo(exp.plusMillis(TIME_REFRESH).getEpochSecond());
        }
    }

    // ===================================================================
    @Nested
    class Others {

        @Test
        void generateOTP_returnsSixDigits() {
            for (int i = 0; i < 20; i++) {
                assertThat(authenticationService.generateOTP()).matches("\\d{6}");
            }
        }

        @Test
        void userInfo_anonymous_throwsUnauthorized() {
            SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken(
                    "key", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));

            AppException ex = assertThrows(AppException.class, () -> authenticationService.userInfo());

            assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.UNAUTHORIZED);
            verifyNoInteractions(userRepository);
        }
    }
}
