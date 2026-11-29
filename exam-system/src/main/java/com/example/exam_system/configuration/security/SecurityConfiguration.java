package com.example.exam_system.configuration.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    private final String[] PUBLIC_POST_ENDPOINT = {
            "/login", "/register", "/refresh-token", "/logout-token",
            "/send-otp", "/verifier-otp", "/change-password",
            "/sales", "/payments"
    };

    private final String[] PUBLIC_GET_ENDPOINT = {
            "/home-page", "/news", "/news-detail/**", // tin tức
            "/courses", "/courses-detail/**", // Khóa học
            "/grammar", "/kanji", "/vocabulary", // Học tập
            "/card", // Flash Card
            "/exams", // Đề thi
    };
    private final CustomJwtDecoder jwtDecoder;
    private final CustomAuthenticationEntryPoint authenticationEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // Cấu hình Cors
        //http.cors(config -> config.configurationSource(corsConfig()));

        // Cấu hình endpoint mặc định
        http.authorizeHttpRequests(config ->
                config.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, PUBLIC_POST_ENDPOINT).permitAll()
                        .requestMatchers(HttpMethod.GET, PUBLIC_GET_ENDPOINT).permitAll()
                        .anyRequest().authenticated());

        // Cấu hình protected endpoint (gửi request kèm token)
        http.oauth2ResourceServer(oauth ->
                oauth.jwt(config -> config.decoder(jwtDecoder)
                                .jwtAuthenticationConverter(converter()))
                        // Bắt lỗi 401
                        .authenticationEntryPoint(authenticationEntryPoint));


        // Cấu hình bắt lỗi 403 ở FilterChain(phân quyền theo endpoint)
        http.exceptionHandling(config ->
                config.accessDeniedHandler(accessDeniedHandler));

        http.csrf(config -> config.disable());
        return http.build();
    }


    @Bean
    public JwtAuthenticationConverter converter() {
        JwtGrantedAuthoritiesConverter grant = new JwtGrantedAuthoritiesConverter();
        grant.setAuthoritiesClaimName("authorities"); // cấu hình đọc claim authorities thay vì claim scope mặc định
        grant.setAuthorityPrefix(""); // bỏ tiền tố SCOPE

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(grant);
        return converter;
    }

    //    @Bean
//    public CorsConfigurationSource corsConfig() {
//        CorsConfiguration configuration = new CorsConfiguration();
//        configuration.setAllowedOriginPatterns(List.of("*"));
//        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE","PATCH", "OPTIONS"));
//        configuration.setAllowedHeaders(List.of("*"));
//        configuration.setAllowCredentials(true);
//        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//        source.registerCorsConfiguration("/**", configuration);
//        return source;
//    }
    @Bean
    public CorsFilter corsConfig() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.addAllowedOrigin("http://localhost:3000");
        configuration.addAllowedMethod("*");
        configuration.addAllowedHeader("*");
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return new CorsFilter(source);
    }
}
