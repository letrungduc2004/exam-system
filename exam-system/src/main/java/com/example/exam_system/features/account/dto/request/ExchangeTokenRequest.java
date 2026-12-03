package com.example.exam_system.features.account.dto.request;

import feign.form.FormProperty;
import lombok.*;

// Body form-urlencoded gửi tới POST https://oauth2.googleapis.com/token
// @FormProperty đặt đúng tên tham số Google yêu cầu (Feign form encoder đọc theo tên field, không theo Jackson)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExchangeTokenRequest {
    @FormProperty("code")
    private String code;

    @FormProperty("client_id")
    private String clientId;

    @FormProperty("client_secret")
    private String clientSecret;

    @FormProperty("redirect_uri")
    private String redirectUri;

    @FormProperty("grant_type")
    private String grantType;

    // PKCE: Google so SHA-256(code_verifier) với code_challenge FE đã gửi ở bước redirect
    @FormProperty("code_verifier")
    private String codeVerifier;
}
