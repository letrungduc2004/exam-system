package com.example.exam_system.features.home_page.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChartPointResponse {
    private String label; // "dd/MM" theo ngày, "T1".."T12" theo tháng
    private Long revenue; // Doanh thu đơn PAID
    private Long newStudents; // Tài khoản đăng ký mới
}
