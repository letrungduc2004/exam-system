package com.example.exam_system.features.course.dto.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaleDetailResponse {
    UUID publicId;
    String userName; // Họ và tên khách hàng
    String phoneNumber; // Số điện thoại
    String coursesTitle; // Khóa học quan tâm
    String timeSale; // Thời gian hẹn tư vấn
    String saleStatus; // Trạng thái tư vấn
    String description; // Nhu cầu học viên
    String saleInformation; // Ghi chú cuộc gọi & chăm sóc
}
