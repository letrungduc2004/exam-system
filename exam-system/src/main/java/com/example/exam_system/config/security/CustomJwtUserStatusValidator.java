package com.example.exam_system.config.security;

import com.example.exam_system.features.account.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Optional;

@Configuration
@RequiredArgsConstructor
public class CustomJwtUserStatusValidator implements OAuth2TokenValidator<Jwt> {
    public static final String ACCOUNT_LOCKED = "account_locked";

    private final UserRepository userRepository;

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        String email = token.getSubject();
        if (email == null) {
            OAuth2Error error = new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN, "token subject does not match any user", null);
            return OAuth2TokenValidatorResult.failure(error);
        }

        boolean status = userRepository.findStatusByEmail(email);
        if (!status) {
            // Taif khoản bị khóa không được đăng nhập
            OAuth2Error error = new OAuth2Error(ACCOUNT_LOCKED, "account has been locked", null);
            return OAuth2TokenValidatorResult.failure(error);
        }
        return OAuth2TokenValidatorResult.success();
    }
}
