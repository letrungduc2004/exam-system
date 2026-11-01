package com.example.exam_system.features.account.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstructorFieldResponse {
    private String fullName;
    private String avatar;
    private String bio;
}
