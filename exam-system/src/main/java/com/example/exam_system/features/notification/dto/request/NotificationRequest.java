package com.example.exam_system.features.notification.dto.request;

import com.example.exam_system.features.account.entity.User;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationRequest {
    private String message;
    private User recipient;
}
