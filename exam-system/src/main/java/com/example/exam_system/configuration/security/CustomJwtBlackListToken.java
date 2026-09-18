package com.example.exam_system.configuration.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

@Configuration
public class CustomOAuth2TokenValidator implements OAuth2TokenValidator<Jwt> {


    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        return null;
    }
}
