package com.example.exam_system.features.payment.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {
    private String orderCode;
    private Double totalPrice;
    private String qrUrl;
}
