package com.example.exam_system.features.account.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

// Body của POST /login-oauth2: FE gửi code Google trả về và code_verifier (PKCE) đã sinh trước khi redirect
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OAuth2LoginRequest {
    @NotBlank(message = "OAUTH2_CODE_EMPTY")
    private String code;

    @NotBlank(message = "OAUTH2_CODE_VERIFIER_EMPTY")
    private String codeVerifier;
}
