package com.example.exam_system.features.account.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.account.dto.request.*;
import com.example.exam_system.features.account.dto.response.*;
import com.example.exam_system.features.account.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/login-oauth2")
    public APIResponse<LoginResponse> outBouthAuthentication(@RequestBody @Valid OAuth2LoginRequest request) {
        APIResponse<LoginResponse> response = APIResponse.<LoginResponse>builder()
                .code(1000)
                .data(authenticationService.outBoundAuthenticated(request))
                .build();
        return response;
    }

    @PostMapping("/login")
    public APIResponse<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        APIResponse<LoginResponse> response = APIResponse.<LoginResponse>builder()
                .code(1000)
                .message("Login Success")
                .data(authenticationService.login(request))
                .build();
        return response;
    }

    @PostMapping("/register")
    public APIResponse<RegisterResponse> register(@RequestBody @Valid RegisterRequest request) {
        APIResponse<RegisterResponse> response = APIResponse.<RegisterResponse>builder()
                .code(1000)
                .message("Create Acoount Success")
                .data(authenticationService.register(request))
                .build();
        return response;
    }

    // mailService send OTP
    @PostMapping("/send-otp")
    public APIResponse<MailResponse> sendOTP(@RequestBody @Valid MailRequest request) {
        APIResponse<MailResponse> response = APIResponse.<MailResponse>builder()
                .code(1000)
                .message("Send success")
                .data(authenticationService.sendOtpToMail(request))
                .build();
        return response;
    }

    // validateOTP
    @PostMapping("/verifier-otp")
    public APIResponse<OTPResponse> verifiedMailAndOTP(@RequestBody @Valid OTPRequest request) {
        APIResponse<OTPResponse> response = APIResponse.<OTPResponse>builder()
                .code(1000)
                .message("verified success")
                .data(authenticationService.verifiedMailAndOTP(request))
                .build();
        return response;
    }

    // Change new Password
    @PostMapping("/change-password")
    public APIResponse<Void> changePassword(@RequestBody @Valid ChangePasswordRequest request) {
        authenticationService.changePassword(request);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Change password success")
                .build();
        return response;
    }

    @PostMapping("/refresh-token")
    public APIResponse<IntrospectResponse> refreshToken(@RequestBody @Valid IntrospectRequest request) {
        APIResponse<IntrospectResponse> response = APIResponse.<IntrospectResponse>builder()
                .code(1000)
                .data(authenticationService.refreshToken(request))
                .build();
        return response;
    }

    @PostMapping("/logout-token")
    public APIResponse<Void> logoutToken(@RequestBody @Valid IntrospectRequest request) {
        authenticationService.logoutToken(request);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Bạn đã đăng xuất")
                .build();
        return response;
    }
}
