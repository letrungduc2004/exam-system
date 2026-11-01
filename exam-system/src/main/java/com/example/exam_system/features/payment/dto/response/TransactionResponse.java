package com.example.exam_system.features.payment.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionResponse {
    private String orderCode; // Mã giao dịch
    private String title; // Tên bài thi
    private LocalDateTime paidAt;// Ngày thanh toán
    private Long unitPrice;// Số tiền
    private String status;// Trạng thái
}
