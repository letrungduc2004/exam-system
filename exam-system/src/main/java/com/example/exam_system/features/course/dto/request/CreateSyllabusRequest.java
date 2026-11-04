package com.example.exam_system.features.course.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateSyllabusRequest {
    @NotBlank(message = "COURSES_SYLLABUS_STAGE_LABEL_EMPTY")
    @Size(max = 255, message = "COURSES_FIELD_TOO_LONG")
    private String stageLabel; // chặng 1

    @NotBlank(message = "COURSES_SYLLABUS_TITLE_EMPTY")
    @Size(max = 255, message = "COURSES_FIELD_TOO_LONG")
    private String title;

    @NotBlank(message = "COURSES_SYLLABUS_CONTENT_EMPTY")
    @Size(max = 255, message = "COURSES_FIELD_TOO_LONG")
    private String content;
}
