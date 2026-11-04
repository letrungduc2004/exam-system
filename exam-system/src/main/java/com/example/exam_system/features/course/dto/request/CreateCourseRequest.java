package com.example.exam_system.features.course.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCourseRequest {
    // Course
    @NotBlank(message = "COURSES_TITLE_EMPTY")
    @Size(max = 255, message = "COURSES_FIELD_TOO_LONG")
    private String title;

    @NotBlank(message = "COURSES_TYPE_EMPTY")
    @Pattern(regexp = "\\s*|JLPT|BJT|IT", message = "COURSES_TYPE_INVALID") // rỗng do @NotBlank báo lỗi
    private String type;

    @NotNull(message = "COURSES_START_EMPTY")
    private Date start; // khai giảng

    @NotBlank(message = "COURSES_SCHEDULE_EMPTY")
    @Size(max = 255, message = "COURSES_FIELD_TOO_LONG")
    private String schedule; // lịch học (thứ 2, 6, 6)

    @NotBlank(message = "COURSES_TIME_SLOT_EMPTY")
    @Size(max = 255, message = "COURSES_FIELD_TOO_LONG")
    private String timeSlot; // giờ học

    @NotNull(message = "COURSES_SIZE_EMPTY")
    @Positive(message = "COURSES_SIZE_INVALID")
    private Long size; // sĩ số

    @NotNull(message = "COURSES_PRICE_EMPTY")
    @PositiveOrZero(message = "COURSES_PRICE_INVALID")
    private Double price;

    @NotNull(message = "COURSES_INSTRUCTOR_EMPTY")
    private UUID publicInstructorId;

    @Valid
    private List<CreateSyllabusRequest> syllabus;

    @Valid
    private List<CreateCourseBatches> batches;
}
