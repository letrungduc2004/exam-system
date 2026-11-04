package com.example.exam_system.configuration.security;

import com.example.exam_system.features.account.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

// Từ chối token của tài khoản đã bị khóa (kể cả token được cấp trước thời điểm khóa)
@Configuration
@RequiredArgsConstructor
public class CustomJwtUserStatusValidator implements OAuth2TokenValidator<Jwt> {
    public static final String ACCOUNT_LOCKED = "account_locked";

    private final UserRepository userRepository;

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        String userName = token.getSubject();

        if (userName != null && userRepository.existsByUserNameAndStatusFalse(userName)) {
            OAuth2Error error = new OAuth2Error(ACCOUNT_LOCKED, "account has been locked", null);
            return OAuth2TokenValidatorResult.failure(error);
        }
        return OAuth2TokenValidatorResult.success();
    }
}
