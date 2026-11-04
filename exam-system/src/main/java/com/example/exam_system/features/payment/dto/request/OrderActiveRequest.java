package com.example.exam_system.features.payment.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderActiveRequest {
    // true: còn hiệu lực, false: khóa bài thi đã mua
    @NotNull(message = "ORDER_ACTIVE_EMPTY")
    private Boolean isActive;
}
