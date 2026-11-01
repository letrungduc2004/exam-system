package com.example.exam_system.features.account.dto.request;

import jakarta.persistence.Column;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstructorRequest {
    private String fullName;
    private String subtitle;
    private String bio;
    private String skill;
}
