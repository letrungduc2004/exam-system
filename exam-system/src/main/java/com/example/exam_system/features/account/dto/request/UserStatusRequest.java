package com.example.exam_system.features.account.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserStatusRequest {
    // true: mở khóa, false: khóa tài khoản
    @NotNull(message = "USER_STATUS_EMPTY")
    private Boolean status;
}
