package com.example.exam_system.features.course.dto.request;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateSaleCourseRequest {
    @NotEmpty(message = "USERNAME_EMPTY")
    private String userName; // Tên người đăng kí khóa học

    @NotEmpty(message = "PHONE_NUMBER_EMPTY")
    private String phoneNumber;

    @NotEmpty(message = "TIME_SALE_EMPTY")
    private String timeSale;

    @NotNull(message = "COURSES_EMPTY")
    private UUID publicCourseId;

    private String description;
}
