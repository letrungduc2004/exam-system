package com.example.exam_system.configuration.security;

import com.example.exam_system.configuration.exception.ErrorCode;
import com.example.exam_system.features.account.repository.InvalidateTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

@Configuration
@RequiredArgsConstructor
public class CustomJwtBlackListToken implements OAuth2TokenValidator<Jwt> {
   private final InvalidateTokenRepository tokenRepository;

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        String jwtID = token.getId();

        if(jwtID == null){
            OAuth2Error error = new OAuth2Error("jwtID can not be null");
            return OAuth2TokenValidatorResult.failure(error);
        }
        if(jwtID != null && tokenRepository.existsById(jwtID)){
            OAuth2Error error = new OAuth2Error("jwtID has exist Blacklist");
            return OAuth2TokenValidatorResult.failure(error);
        }
        return OAuth2TokenValidatorResult.success();
    }
}
