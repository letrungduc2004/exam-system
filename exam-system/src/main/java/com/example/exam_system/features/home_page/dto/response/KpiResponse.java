package com.example.exam_system.features.home_page.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KpiResponse {
    private KpiMetricResponse revenue; // Doanh thu đơn PAID (VND)
    private KpiMetricResponse activeLearners; // Học viên có làm bài trong kỳ
    private KpiMetricResponse newUsers; // Tài khoản đăng ký mới
    private KpiMetricResponse submissions; // Số bài đã nộp
    private KpiMetricResponse passRate; // Tỉ lệ đạt (%)
    private KpiMetricResponse openBatches; // Lớp đang mở (không so sánh kỳ trước)
}
