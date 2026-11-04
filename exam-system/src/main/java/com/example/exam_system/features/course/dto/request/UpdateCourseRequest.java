package com.example.exam_system.features.course.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
public class UpdateCourseRequest {
    @NotBlank(message = "COURSES_TITLE_EMPTY")
    @Size(max = 255, message = "COURSES_FIELD_TOO_LONG")
    String title;

    @NotBlank(message = "COURSES_TYPE_EMPTY")
    @Pattern(regexp = "\\s*|JLPT|BJT|IT", message = "COURSES_TYPE_INVALID") // rỗng do @NotBlank báo lỗi
    String type;

    @NotNull(message = "COURSES_START_EMPTY")
    Date start;

    @NotBlank(message = "COURSES_SCHEDULE_EMPTY")
    @Size(max = 255, message = "COURSES_FIELD_TOO_LONG")
    String schedule;

    @NotBlank(message = "COURSES_TIME_SLOT_EMPTY")
    @Size(max = 255, message = "COURSES_FIELD_TOO_LONG")
    String timeSlot;

    @NotNull(message = "COURSES_SIZE_EMPTY")
    @Positive(message = "COURSES_SIZE_INVALID")
    Long size;

    @NotNull(message = "COURSES_PRICE_EMPTY")
    @PositiveOrZero(message = "COURSES_PRICE_INVALID")
    Double price;

    @NotNull(message = "COURSES_INSTRUCTOR_EMPTY")
    UUID publicInstructorId;
}
