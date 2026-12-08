package features.account.controller;

import com.example.exam_system.ExamSystemApplication;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.dto.request.*;
import com.example.exam_system.features.account.dto.response.*;
import com.example.exam_system.features.account.service.AuthenticationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.Date;
import java.util.List;
import java.util.UUID;

// Test các API xác thực: tất cả đều là endpoint public (PUBLIC_POST_ENDPOINT) nên không cần @WithMockUser
@SpringBootTest(classes = ExamSystemApplication.class)
@AutoConfigureMockMvc // Giả lập gửi request đến API trong controller
public class AuthenticationControllerTest {

    @Autowired
    private MockMvc mockMvc; // Gửi request giả lập

    @MockBean
    private AuthenticationService authenticationService; // Giả lập kết quả service trả về

    private final ObjectMapper mapper = new ObjectMapper();

    private LoginResponse loginResponse;

    @BeforeEach
    void initData() {
        loginResponse = LoginResponse.builder()
                .token("access-token")
                .role(List.of("USER"))
                .authenticated(true)
                .build();
    }

    // Hàm tiện ích: gửi POST kèm body JSON đến url
    private ResultActions postJson(String url, Object body) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.post(url)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(mapper.writeValueAsString(body)));
    }

    // ===================== POST /login-oauth2 =====================

    @Test
    void loginOAuth2_validRequest_success() throws Exception {
        // Given
        OAuth2LoginRequest request = OAuth2LoginRequest.builder()
                .code("google-code")
                .codeVerifier("pkce-verifier")
                .build();
        Mockito.when(authenticationService.outBoundAuthenticated(ArgumentMatchers.any(OAuth2LoginRequest.class)))
                .thenReturn(loginResponse);

        // When - Then
        postJson("/login-oauth2", request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").doesNotExist())
                .andExpect(MockMvcResultMatchers.jsonPath("data.token").value("access-token"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.role[0]").value("USER"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.authenticated").value(true));
    }

    @Test
    void loginOAuth2_googleFailed_badRequest() throws Exception {
        // Given: service ném lỗi khi Google từ chối code
        OAuth2LoginRequest request = OAuth2LoginRequest.builder()
                .code("google-code")
                .codeVerifier("pkce-verifier")
                .build();
        Mockito.when(authenticationService.outBoundAuthenticated(ArgumentMatchers.any(OAuth2LoginRequest.class)))
                .thenThrow(new AppException(ErrorCode.GOOGLE_LOGIN_FAILED));

        postJson("/login-oauth2", request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(2009))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.GOOGLE_LOGIN_FAILED.getMessage()));
    }

    // ===================== POST /login =====================

    @Test
    void login_validRequest_success() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .email("user@gmail.com")
                .password("Password123")
                .build();
        Mockito.when(authenticationService.login(ArgumentMatchers.any(LoginRequest.class)))
                .thenReturn(loginResponse);

        postJson("/login", request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Login Success"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.token").value("access-token"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.authenticated").value(true));
    }

    @Test
    void login_emptyEmail_badRequest() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .email("")
                .password("Password123")
                .build();

        postJson("/login", request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4004))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.EMAIL_EMPTY.getMessage()));
        Mockito.verifyNoInteractions(authenticationService);
    }

    @Test
    void login_wrongCredential_notFound() throws Exception {
        // Given: định dạng hợp lệ nhưng sai email/mật khẩu -> service ném lỗi
        LoginRequest request = LoginRequest.builder()
                .email("user@gmail.com")
                .password("Password123")
                .build();
        Mockito.when(authenticationService.login(ArgumentMatchers.any(LoginRequest.class)))
                .thenThrow(new AppException(ErrorCode.USERNAME_PASSWORD_NOT_FOUND));

        postJson("/login", request)
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.USERNAME_PASSWORD_NOT_FOUND.getMessage()));
    }

    @Test
    void login_accountLocked_forbidden() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .email("user@gmail.com")
                .password("Password123")
                .build();
        Mockito.when(authenticationService.login(ArgumentMatchers.any(LoginRequest.class)))
                .thenThrow(new AppException(ErrorCode.ACCOUNT_LOCKED));

        postJson("/login", request)
                .andExpect(MockMvcResultMatchers.status().isForbidden())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4008))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.ACCOUNT_LOCKED.getMessage()));
    }

    // ===================== POST /register =====================

    @Test
    void register_validRequest_success() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Lê Trung Đức")
                .email("user@gmail.com")
                .password("Password123")
                .confirmPassword("Password123")
                .build();
        UUID id = UUID.randomUUID();
        RegisterResponse response = RegisterResponse.builder()
                .id(id)
                .fullName("Lê Trung Đức")
                .email("user@gmail.com")
                .createdAt(new Date())
                .build();
        Mockito.when(authenticationService.register(ArgumentMatchers.any(RegisterRequest.class)))
                .thenReturn(response);

        postJson("/register", request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Create Acoount Success"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.id").value(id.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("data.fullName").value("Lê Trung Đức"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.email").value("user@gmail.com"));
    }

    @Test
    void register_userAlreadyExists_conflict() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Lê Trung Đức")
                .email("user@gmail.com")
                .password("Password123")
                .confirmPassword("Password123")
                .build();
        Mockito.when(authenticationService.register(ArgumentMatchers.any(RegisterRequest.class)))
                .thenThrow(new AppException(ErrorCode.USER_ALREADY_EXISTS));

        postJson("/register", request)
                .andExpect(MockMvcResultMatchers.status().isConflict())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4001))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.USER_ALREADY_EXISTS.getMessage()));
    }

    @Test
    void register_confirmPasswordNotMatch_badRequest() throws Exception {
        // Hai mật khẩu đều đúng định dạng nhưng không khớp -> service kiểm tra
        RegisterRequest request = RegisterRequest.builder()
                .fullName("Lê Trung Đức")
                .email("user@gmail.com")
                .password("Password123")
                .confirmPassword("Password456")
                .build();
        Mockito.when(authenticationService.register(ArgumentMatchers.any(RegisterRequest.class)))
                .thenThrow(new AppException(ErrorCode.CONFIRM_PASSWORD));

        postJson("/register", request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4007))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.CONFIRM_PASSWORD.getMessage()));
    }

    // ===================== POST /send-otp =====================

    @Test
    void sendOtp_validRequest_success() throws Exception {
        MailRequest request = MailRequest.builder().email("user@gmail.com").build();
        MailResponse response = MailResponse.builder()
                .recipient(new String[]{"user@gmail.com"})
                .title("Mã OTP")
                .content("123456")
                .build();
        Mockito.when(authenticationService.sendOtpToMail(ArgumentMatchers.any(MailRequest.class)))
                .thenReturn(response);

        postJson("/send-otp", request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Send success"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.recipient[0]").value("user@gmail.com"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.title").value("Mã OTP"));
    }

    @Test
    void sendOtp_mailNotFound_notFound() throws Exception {
        MailRequest request = MailRequest.builder().email("user@gmail.com").build();
        Mockito.when(authenticationService.sendOtpToMail(ArgumentMatchers.any(MailRequest.class)))
                .thenThrow(new AppException(ErrorCode.MAIL_NOT_FOUND));

        postJson("/send-otp", request)
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.MAIL_NOT_FOUND.getMessage()));
    }

    // ===================== POST /verifier-otp =====================

    @Test
    void verifierOtp_validRequest_success() throws Exception {
        OTPRequest request = OTPRequest.builder().email("user@gmail.com").otp("123456").build();
        Mockito.when(authenticationService.verifiedMailAndOTP(ArgumentMatchers.any(OTPRequest.class)))
                .thenReturn(OTPResponse.builder().verified(true).build());

        postJson("/verifier-otp", request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("verified success"))
                .andExpect(MockMvcResultMatchers.jsonPath("data.verified").value(true));
    }

    @Test
    void verifierOtp_wrongOtp_badRequest() throws Exception {
        OTPRequest request = OTPRequest.builder().email("user@gmail.com").otp("000000").build();
        Mockito.when(authenticationService.verifiedMailAndOTP(ArgumentMatchers.any(OTPRequest.class)))
                .thenThrow(new AppException(ErrorCode.OTP_INVALID));

        postJson("/verifier-otp", request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.OTP_INVALID.getMessage()));
    }

    @Test
    void verifierOtp_expiredOtp_badRequest() throws Exception {
        OTPRequest request = OTPRequest.builder().email("user@gmail.com").otp("123456").build();
        Mockito.when(authenticationService.verifiedMailAndOTP(ArgumentMatchers.any(OTPRequest.class)))
                .thenThrow(new AppException(ErrorCode.OTP_EXPIRATION_TIME));

        postJson("/verifier-otp", request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.OTP_EXPIRATION_TIME.getMessage()));
    }

    // ===================== POST /change-password =====================

    @Test
    void changePassword_validRequest_success() throws Exception {
        ChangePasswordRequest request = ChangePasswordRequest.builder()
                .email("user@gmail.com")
                .password("NewPass123")
                .confirmPassword("NewPass123")
                .build();
        // Method trả về void -> mặc định Mockito không làm gì

        postJson("/change-password", request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Change password success"))
                .andExpect(MockMvcResultMatchers.jsonPath("data").doesNotExist());
        Mockito.verify(authenticationService, Mockito.times(1))
                .changePassword(ArgumentMatchers.any(ChangePasswordRequest.class));
    }

    @Test
    void changePassword_confirmNotMatch_badRequest() throws Exception {
        ChangePasswordRequest request = ChangePasswordRequest.builder()
                .email("user@gmail.com")
                .password("NewPass123")
                .confirmPassword("NewPass456")
                .build();
        Mockito.doThrow(new AppException(ErrorCode.CONFIRM_PASSWORD))
                .when(authenticationService).changePassword(ArgumentMatchers.any(ChangePasswordRequest.class));

        postJson("/change-password", request)
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(4007))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.CONFIRM_PASSWORD.getMessage()));
    }

    // ===================== POST /refresh-token =====================

    @Test
    void refreshToken_validRequest_success() throws Exception {
        IntrospectRequest request = IntrospectRequest.builder().token("old-token").build();
        Mockito.when(authenticationService.refreshToken(ArgumentMatchers.any(IntrospectRequest.class)))
                .thenReturn(IntrospectResponse.builder().token("new-token").build());

        postJson("/refresh-token", request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("data.token").value("new-token"));
    }

    @Test
    void refreshToken_expiredToken_unauthorized() throws Exception {
        IntrospectRequest request = IntrospectRequest.builder().token("expired-token").build();
        Mockito.when(authenticationService.refreshToken(ArgumentMatchers.any(IntrospectRequest.class)))
                .thenThrow(new AppException(ErrorCode.TOKEN_EXPIRED));

        postJson("/refresh-token", request)
                .andExpect(MockMvcResultMatchers.status().isUnauthorized())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(2002))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.TOKEN_EXPIRED.getMessage()));
    }

    // ===================== POST /logout-token =====================

    @Test
    void logoutToken_validRequest_success() throws Exception {
        IntrospectRequest request = IntrospectRequest.builder().token("access-token").build();

        postJson("/logout-token", request)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(1000))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value("Bạn đã đăng xuất"))
                .andExpect(MockMvcResultMatchers.jsonPath("data").doesNotExist());
        Mockito.verify(authenticationService, Mockito.times(1))
                .logoutToken(ArgumentMatchers.any(IntrospectRequest.class));
    }

    @Test
    void logoutToken_invalidToken_unauthorized() throws Exception {
        IntrospectRequest request = IntrospectRequest.builder().token("fake-token").build();
        Mockito.doThrow(new AppException(ErrorCode.INVALID_TOKEN))
                .when(authenticationService).logoutToken(ArgumentMatchers.any(IntrospectRequest.class));

        postJson("/logout-token", request)
                .andExpect(MockMvcResultMatchers.status().isUnauthorized())
                .andExpect(MockMvcResultMatchers.jsonPath("code").value(2003))
                .andExpect(MockMvcResultMatchers.jsonPath("message").value(ErrorCode.INVALID_TOKEN.getMessage()));
    }
}
