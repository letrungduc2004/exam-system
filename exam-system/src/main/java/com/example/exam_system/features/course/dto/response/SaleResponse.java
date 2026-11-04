package com.example.exam_system.features.course.dto.response;


import jakarta.persistence.Column;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaleResponse {
    UUID publicId;
    String coursesTitle; // Khóa học quan tâm
    String userName; // Tên người đăng kí khóa học
    String phoneNumber;
    String timeSale; // Thời gian tư vấn
    String saleStatus; // trạng thái: chờ tư vấn, đã tư vấn, hủy
}
