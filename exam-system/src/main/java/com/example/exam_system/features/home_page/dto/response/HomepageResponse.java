package com.example.exam_system.features.home_page.dto.response;

import com.example.exam_system.common.enums.HomepagePeriod;
import com.example.exam_system.features.payment.dto.response.AdminTransactionResponse;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HomepageResponse {
    private HomepagePeriod period; // Bộ lọc đang áp dụng
    private LocalDate fromDate; // Ngày bắt đầu kỳ (gồm)
    private LocalDate toDate; // Ngày kết thúc kỳ (gồm, = hôm nay)
    private KpiResponse kpi;
    private List<ChartPointResponse> chart;
    private List<AdminTransactionResponse> latestOrders;
    private List<OpenBatchResponse> openBatches;
    private List<ActivityResponse> recentActivities;
}
