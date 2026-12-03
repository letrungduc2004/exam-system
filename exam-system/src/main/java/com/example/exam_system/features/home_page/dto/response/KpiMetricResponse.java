package com.example.exam_system.features.home_page.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KpiMetricResponse {
    private Number value; // Giá trị kỳ hiện tại
    private Number previousValue; // Giá trị kỳ trước cùng độ dài (null = không so sánh)
    // % thay đổi so với kỳ trước, làm tròn 1 chữ số; null = kỳ trước bằng 0 hoặc không so sánh
    // Riêng passRate: là chênh lệch điểm phần trăm (value - previousValue)
    private Double changePercent;
}
