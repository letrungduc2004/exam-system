package com.example.exam_system.features.account.dto.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstructorSummaryResponse {
    private UUID publicInstructorId;
    private String fullName;
    private String avatar;
}
