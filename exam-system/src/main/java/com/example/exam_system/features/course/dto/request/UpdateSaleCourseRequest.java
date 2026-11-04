package com.example.exam_system.features.course.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateSaleCourseRequest {
    @NotEmpty(message = "SALE_STATUS_EMPTY")
    private String saleStatus; // Trạng thái tư vấn: PENDING, ENROLLED, CANCELLED

    private String description; // Nhu cầu học viên (không bắt buộc)

    private String saleInformation; // Ghi chú cuộc gọi & chăm sóc (không bắt buộc)
}
