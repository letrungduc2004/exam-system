package com.example.exam_system.features.payment.entity;

import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.exam.entity.Exam;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(unique = true, nullable = false)
    String orderCode;

    @Column(nullable = false)
    Long unitPrice;

    // PENDING, PAID, CANCELLED
    @Column(nullable = false)
    String status;

    @Column(nullable = false)
    LocalDateTime createdAt;

    LocalDateTime paidAt;

    // Admin có thể khóa nếu người dùng vi phạm chính sách
    boolean isActive;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    User user;

    @ManyToOne
    @JoinColumn(name = "exam_id")
    Exam exam;
}
