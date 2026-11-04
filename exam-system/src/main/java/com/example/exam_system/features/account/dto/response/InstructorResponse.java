package com.example.exam_system.features.account.dto.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstructorResponse {
    private UUID publicInstructorId;
    private String fullName; // Tên giảng viên
    private String avatar;
    private String subtitle;
    private String bio;
    private String skill;
}
