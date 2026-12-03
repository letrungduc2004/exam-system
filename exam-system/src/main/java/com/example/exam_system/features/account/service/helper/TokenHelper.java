package com.example.exam_system.features.account.service.helper;

import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.entity.Permission;
import com.example.exam_system.features.account.entity.Role;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.repository.InvalidateTokenRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.time.Instant;
import java.util.Date;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TokenHelper {
    @Value("${jwt.time-expiration}")
    private long expirationTime;

    @Value("${jwt.sign-key}")
    private String SIGN_KEY;

    private final InvalidateTokenRepository invalidateTokenRepository;

    // Tạo Token: header: chứa thuật toán kí(HS256)
    //            payload: chứa thông tin (người dùng, thời gian tạo - hạn token)
    //            signature: chữ kí số tạo từ header + payload + secret key
    public String createToken(User user) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS256);
        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject(user.getEmail())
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

    public SignedJWT verifyToken(String token) {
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

    public String getRoleAndPermission(User user) {
        StringJoiner joiner = new StringJoiner(" ");
        Set<Role> roles = user.getRoles();
        for (com.example.exam_system.features.account.entity.Role r : roles) {
            joiner.add("ROLE_" + r.getName());
            Set<Permission> permissions = r.getPermissions();
            for (Permission p : permissions) {
                joiner.add(p.getName());
            }
        }
        return joiner.toString();
    }
}
