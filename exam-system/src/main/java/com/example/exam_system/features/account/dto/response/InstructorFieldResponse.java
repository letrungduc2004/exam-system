package com.example.exam_system.features.account.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstructorResponse {
    private String fullName;
    private String avatar;
    private String subtitle;
    private String bio;
    private String skill;
}
