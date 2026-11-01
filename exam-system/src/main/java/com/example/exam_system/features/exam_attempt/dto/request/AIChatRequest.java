package com.example.exam_system.features.exam_attempt.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIChatRequest {
    private Long questionId;
    private String request;
}
