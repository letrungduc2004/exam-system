package com.example.exam_system.features.course.dto.request;

import jakarta.persistence.Column;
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
    private String title;
    private String type;
    private Date start; // khai giảng
    private String schedule; // lịch học (thứ 2, 6, 6)
    private String timeSlot; // giờ học
    private Long size; // sĩ số
    private Double price;

    private UUID publicInstructorId;

    private List<CreateSyllabusRequest> syllabus;
    private List<CreateCourseBatches> batches;
}
