package com.example.exam_system.features.notification.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

/**
 * Thông tin đi kèm mỗi ticket SSE: ticket này của user nào, hết hạn lúc nào.
 * Chỉ dùng nội bộ trong BE (lưu trong bộ nhớ của SseTicketService), KHÔNG trả về cho FE.
 */
@Getter
@AllArgsConstructor
public class TicketInfo {
    private final UUID userId;    // chủ của ticket
    private final long expiresAt; // thời điểm hết hạn (mili giây)
}
