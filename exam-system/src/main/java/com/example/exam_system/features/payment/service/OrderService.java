package com.example.exam_system.features.payment.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class PaymentService {

    @Value("${sepay.webhook.api-key}")
    private String expectedApiKey;

    public void verifyApiKey(String authHeader) {
        if (authHeader == null || authHeader.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing Authorization header");
        }
        String expected = "Apikey " + expectedApiKey;
        // So sánh an toàn, tránh timing attack (MessageDigest = equal)
        boolean matches = MessageDigest.isEqual(
                authHeader.getBytes(StandardCharsets.UTF_8),
                expected.getBytes(StandardCharsets.UTF_8)
        );
        if (!matches) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid API key");
        }
    }

//    private String computeHmacHex(String data) {
//        try {
//            Mac mac = Mac.getInstance("HmacSHA256");
//            mac.init(new SecretKeySpec(hmacSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
//            byte[] hashBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
//            return HexFormat.of().formatHex(hashBytes); // dạng hex, ví dụ "a3f5c8e9..."
//        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
//            throw new IllegalStateException("Không thể tính HMAC", e);
//        }
//    }
}
