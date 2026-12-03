package com.example.exam_system.features.notification.service;

import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.repository.UserRepository;
import com.example.exam_system.features.account.service.AuthenticationService;
import com.example.exam_system.features.notification.dto.response.NotificationResponse;
import com.example.exam_system.features.notification.dto.response.SseTicketResponse;
import com.example.exam_system.features.notification.entity.Notification;
import com.example.exam_system.features.notification.mapper.NotificationMapping;
import com.example.exam_system.features.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final Map<UUID, List<SseEmitter>> emitterMap = new ConcurrentHashMap<>();
    private final NotificationRepository notificationRepository;
    private final AuthenticationService authenticationService;
    private final NotificationMapping notificationMapping;
    private final SseTicketService sseTicketService;
    private final UserRepository userRepository;

    // Lấy danh sách thông báo của user đang đăng nhập (lọc theo trạng thái đọc nếu có)
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotification(Boolean isRead) {
        User user = authenticationService.userInfo();
        List<Notification> notifications = notificationRepository.findNotifications(user.getId(), isRead);
        return notificationMapping.toNotiListResponse(notifications);
    }


    // Cấp ticket mở SSE cho admin đang đăng nhập (request này đã qua kiểm tra JWT)
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public SseTicketResponse issueSseTicket() {
        User user = authenticationService.userInfo();
        SseTicketResponse response = SseTicketResponse.builder()
                .ticket(sseTicketService.issueTicket(user.getId()))
                .expiresIn(SseTicketService.TICKET_TTL_MILLIS / 1000)
                .build();
        return response;
    }

    // /connection là endpoint public (EventSource không gửi được JWT): xác định user qua ticket
    public SseEmitter getConnection(String ticket) {
        UUID userId = sseTicketService.consumeTicket(ticket);
        // Tài khoản bị khoá hoặc bị xoá trong lúc ticket còn hiệu lực thì không cho kết nối
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.SSE_TICKET_INVALID));
        if (!user.isStatus()) {
            throw new AppException(ErrorCode.ACCOUNT_LOCKED);
        }
        SseEmitter emitter = new SseEmitter(30 * 60 * 1000L);
        emitterMap.computeIfAbsent(userId, k -> new CopyOnWriteArrayList<>()).add(emitter);

        Runnable cleanup = () -> {
            List<SseEmitter> list = emitterMap.get(userId);
            if (list != null) {
                list.remove(emitter);
                if (list.isEmpty()) {
                    emitterMap.remove(userId);
                }
            }
        };
        // Dọn dẹp SseEmitter khi client ngắt / timeout / lỗi
        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError(e -> cleanup.run());
        try {
            emitter.send(SseEmitter.event().name("connected")
                    .data("to client " + userId));
        } catch (IOException e) {
            cleanup.run();
        }
        return emitter;
    }


    @Transactional(rollbackFor = Exception.class)
    public void pushNotification(String message, User recipient) {
        // Người nhận: recipient
        Notification notification = new Notification();
        notification.setContent(message);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setUser(recipient);
        notification.setRead(false);
        notificationRepository.save(notification);
        // KIỂM TRA account ONLINE ĐỂ ĐẨY QUA SSE
        List<SseEmitter> online = emitterMap.get(recipient.getId());
        if (online != null && !online.isEmpty()) {
            // Chuyển sang DTO ngay khi còn trong transaction; việc gửi thì đợi commit
            NotificationResponse response = notificationMapping.toNotiResponse(notification);
            UUID recipientId = recipient.getId();
            Long notificationId = notification.getId();
            runAfterCommit(() -> sendToOnlineClients(recipientId, notificationId, response));
        }
    }

    // Đang trong transaction thì chỉ gửi sau khi commit: rollback không để lại thông báo "ma" trên màn hình người nhận
    private void runAfterCommit(Runnable task) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            task.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                task.run();
            }
        });
    }

    // Lỗi gửi SSE không được lan ra ngoài: thông báo đã lưu DB, người nhận vẫn thấy khi tải lại danh sách
    private void sendToOnlineClients(UUID recipientId, Long notificationId, NotificationResponse response) {
        List<SseEmitter> emitters = emitterMap.get(recipientId);
        if (emitters == null) {
            return;
        }
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .id(String.valueOf(notificationId))
                        .name("notification")
                        .data(response));
            } catch (IOException | RuntimeException e) {
                // RuntimeException: emitter đã đóng / hết hạn (IllegalStateException)
                emitters.remove(emitter);
            }
        }
    }


    @Transactional(rollbackFor = Exception.class)
    public void readNotification() {
        User user = authenticationService.userInfo();
        // Đánh dấu đã đọc toàn bộ thông báo chưa đọc của user
        notificationRepository.markAllAsRead(user.getId());
    }


    @Transactional(rollbackFor = Exception.class)
    public void deleteAllOfUser(UUID userId) {
        notificationRepository.deleteAllByUserId(userId);
    }

    @Scheduled(fixedRate = 20_000)
    public void heartbeat() {
        for (List<SseEmitter> list : emitterMap.values()) {
            // CopyOnWriteArrayList: xóa trong lúc duyệt an toàn
            for (SseEmitter em : list) {
                try {
                    em.send(SseEmitter.event().comment("ping"));
                } catch (IOException | RuntimeException e) {
                    list.remove(em);
                }
            }
        }
    }
}
