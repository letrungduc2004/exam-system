package com.example.exam_system.features.course.dto.request;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCourseBatches {
    private String title; // Lớp N3 - K15
    private Date start; // khai giảng 20/09
    private String schedule; // Tối 3,5,7 - (19:30 - 21:30)
    private Long maxSize;
    private Long currentSize;
}
