package com.example.exam_system.features.account.dto.response;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {
    private String token;
    private List<String> role;
    private boolean authenticated;
}
