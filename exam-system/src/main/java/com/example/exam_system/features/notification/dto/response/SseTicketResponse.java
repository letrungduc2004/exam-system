package com.example.exam_system.features.notification.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SseTicketResponse {
    private String ticket;
    private long expiresIn;
}
