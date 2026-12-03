package com.example.exam_system.features.notification.service;

import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.notification.model.TicketInfo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cấp và kiểm tra ticket mở kết nối SSE.
 * EventSource của trình duyệt không gửi được header Authorization, nên FE dùng JWT để xin ticket
 * (POST /sse-ticket), rồi mở GET /connection?ticket=... bằng ticket đó.
 * Ticket là chuỗi ngẫu nhiên, sống ngắn và chỉ dùng được một lần.
 */
@Service
public class SseTicketService {

    // Thời gian sống của ticket: đủ để FE mở EventSource ngay sau khi nhận
    public static final long TICKET_TTL_MILLIS = 30_000L;
    private final Map<String, TicketInfo> tickets = new ConcurrentHashMap<>();

    // Tạo ticket
    public String issueTicket(UUID userId) {
        String ticket = UUID.randomUUID().toString();
        tickets.put(ticket, new TicketInfo(userId, System.currentTimeMillis() + TICKET_TTL_MILLIS));
        return ticket;
    }

    // Lấy userId từ ticket và xoá ticket ngay (dùng một lần); ticket sai hoặc hết hạn → lỗi 401
    public UUID consumeTicket(String ticket) {
        if (ticket == null || ticket.isBlank()) {
            throw new AppException(ErrorCode.SSE_TICKET_INVALID);
        }
        TicketInfo info = tickets.get(ticket);
        tickets.remove(ticket);
        if (info == null || info.getExpiresAt() < System.currentTimeMillis()) {
            throw new AppException(ErrorCode.SSE_TICKET_INVALID);
        }
        return info.getUserId();
    }

    // Dọn các ticket đã hết hạn
    @Scheduled(fixedRate = 60_000)
    public void cleanupExpiredTickets() {
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<String, TicketInfo>> iterator = tickets.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, TicketInfo> entry = iterator.next();
            if (entry.getValue().getExpiresAt() < now) {
                iterator.remove();
            }
        }
    }
}
