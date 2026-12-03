package com.example.exam_system.features.notification.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.notification.dto.response.NotificationResponse;
import com.example.exam_system.features.notification.dto.response.SseTicketResponse;
import com.example.exam_system.features.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    // Cấp ticket dùng một lần để mở kết nối SSE
    @PostMapping("/sse-ticket")
    public APIResponse<SseTicketResponse> issueSseTicket() {
        APIResponse<SseTicketResponse> response = APIResponse.<SseTicketResponse>builder()
                .code(1000)
                .data(notificationService.issueSseTicket())
                .message("Cấp mã kết nối thông báo thành công")
                .build();
        return response;
    }

    // Kết nối SSE: endpoint public, xác thực bằng ticket
    @GetMapping(value = "/connection", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter connectNotification(@RequestParam(required = false) String ticket) {
        return notificationService.getConnection(ticket);
    }

    // Lấy thông báo
    @GetMapping("/notification")
    public APIResponse<List<NotificationResponse>> getNotification(
            @RequestParam(required = false) Boolean isRead) {
        APIResponse<List<NotificationResponse>> response = APIResponse.<List<NotificationResponse>>builder()
                .code(1000)
                .data(notificationService.getNotification(isRead))
                .message("Lấy danh sách thông báo thành công")
                .build();
        return response;
    }

    // Đánh dấu đọc thông báo
    @PatchMapping("/notification")
    public APIResponse<Void> readNotification() {
        notificationService.readNotification();
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Đã đọc toàn bộ thông báo")
                .build();
        return response;
    }
}
