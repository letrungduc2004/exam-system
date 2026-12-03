package com.example.exam_system.features.notification.repository;

import com.example.exam_system.features.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    // Hiển thị toàn bộ thông báo của user, thông báo chưa đọc hiển thị lên đầu
    // Sắp xếp thời gian mới nhất -> cũ nhất
    @Query("select n from Notification n " +
            "where n.user.id = :userId " +
            "and (:isRead is null or n.isRead = :isRead) " +
            "order by n.isRead asc, n.createdAt desc")
    List<Notification> findNotifications(@Param("userId") UUID userId, @Param("isRead") Boolean isRead);

    // Đánh dấu đã đọc toàn bộ thông báo chưa đọc của user
    @Modifying
    @Query("update Notification n set n.isRead = true where n.user.id = :userId and n.isRead = false")
    int markAllAsRead(@Param("userId") UUID userId);

    // Xóa toàn bộ thông báo của 1 user (trước khi xóa user, tránh lỗi khóa ngoại)
    @Modifying
    @Query("delete from Notification n where n.user.id = :userId")
    int deleteAllByUserId(@Param("userId") UUID userId);
}
