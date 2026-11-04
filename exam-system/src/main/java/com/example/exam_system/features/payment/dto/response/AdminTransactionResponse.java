package com.example.exam_system.features.payment.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminTransactionResponse {
    private String orderCode; // Mã giao dịch
    private UUID userId; // Id người mua bài thi
    private String fullName; // Tên người mua
    private String title; // Bài thi đã mua
    private Long unitPrice; // Giá bài thi
    private String status; // Trạng thái
    private LocalDateTime paidAt; // Thời gian
    // Dùng Boolean để JSON trả về đúng key "isActive"
    private Boolean isActive; // Hiệu lực
}
