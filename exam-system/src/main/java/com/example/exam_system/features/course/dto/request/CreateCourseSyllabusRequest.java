package com.example.exam_system.features.course.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCourseSyllabusRequest {
    @NotNull(message = "COURSES_EMPTY")
    private UUID publicCourseId;

    @NotBlank(message = "COURSES_SYLLABUS_STAGE_LABEL_EMPTY")
    @Size(max = 255, message = "COURSES_FIELD_TOO_LONG")
    private String stageLabel; // Chặng 1, 2, 3

    @NotBlank(message = "COURSES_SYLLABUS_TITLE_EMPTY")
    @Size(max = 255, message = "COURSES_FIELD_TOO_LONG")
    private String title; // Nội dung chặng

    @NotBlank(message = "COURSES_SYLLABUS_CONTENT_EMPTY")
    @Size(max = 255, message = "COURSES_FIELD_TOO_LONG")
    private String content; // Nội dung bài học theo chặng
}
