package com.example.exam_system.features.course.dto.response;

import jakarta.persistence.Column;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCourse {
    private String title;
    private String type;
    private Date start; // khai giảng
    private String schedule; // lịch học (thứ 2, 6, 6)
    private Date timeSlot; // giờ học
    private Long size; // sĩ số
    private Double price;

    private long instructorId;

}
