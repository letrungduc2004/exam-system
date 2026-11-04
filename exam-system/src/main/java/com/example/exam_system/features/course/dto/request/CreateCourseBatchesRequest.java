package com.example.exam_system.features.course.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCourseBatchesRequest {
    @NotNull(message = "COURSES_EMPTY")
    private UUID publicCourseId;

    @NotBlank(message = "COURSES_BATCHES_TITLE_EMPTY")
    @Size(max = 255, message = "COURSES_FIELD_TOO_LONG")
    private String title; // Lớp N3 - K15

    @NotNull(message = "COURSES_BATCHES_START_EMPTY")
    private Date start; // khai giảng 20/09

    @NotBlank(message = "COURSES_BATCHES_EMPTY")
    @Size(max = 255, message = "COURSES_FIELD_TOO_LONG")
    private String schedule; // Tối 3,5,7 - (19:30 - 21:30)

    @NotNull(message = "COURSES_BATCHES_SIZE_EMPTY")
    @Positive(message = "COURSES_BATCHES_SIZE_INVALID")
    private Long maxSize; // Sĩ số tối đa

    @NotNull(message = "COURSES_BATCHES_SIZE_EMPTY")
    @PositiveOrZero(message = "COURSES_BATCHES_SIZE_INVALID")
    private Long currentSize; // Sĩ số hiện tại
}
