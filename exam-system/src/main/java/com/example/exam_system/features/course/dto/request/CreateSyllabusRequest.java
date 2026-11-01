package com.example.exam_system.features.course.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateSyllabusRequest {
    private String stageLabel; // chặng 1
    private String title;
    private String content;
}
