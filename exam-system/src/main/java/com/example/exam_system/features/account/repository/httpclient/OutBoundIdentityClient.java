package com.example.exam_system.features.account.repository.httpclient;

import com.example.exam_system.features.account.dto.request.ExchangeTokenRequest;
import com.example.exam_system.features.account.dto.response.ExchangeTokenResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "outBound-identity"
        , url = "https://oauth2.googleapis.com")
public interface OutBoundIdentityClient  {
    // Bước 5: đổi authorization code (+ code_verifier) lấy access_token, gửi dạng form-urlencoded
    @PostMapping(value = "/token",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ExchangeTokenResponse exchangeToken(@RequestBody ExchangeTokenRequest request);
}
