package com.example.exam_system.features.course.entity;

import com.example.exam_system.features.account.entity.Instructor;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.util.UUID;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Table(name = "courses")
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "public_id", unique = true, updatable = false, nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    UUID publicId;

    @Column(nullable = false, unique = true)
    String title;

    @Column(nullable = false)
    String type; // BJT, JLPT, IT

    @Column(nullable = false)
    String img;

    @Column(nullable = false)
    Date start; // khai giảng

    @Column(nullable = false)
    String schedule; // lịch học (thứ 2, 6, 6)

    @Column(name = "time_slot", nullable = false)
    String timeSlot; // giờ học

    @Column(nullable = false)
    Long size; // sĩ số

    @Column(name = "price", nullable = false)
    Double price;

    @Column(name = "evaluate")
    private Double evaluate; // đánh giá

    @Column(name = "user_count")
    private Long userCount; // số người dùng

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instructor_id")
    Instructor instructor;

    @Column(name = "active", nullable = false, columnDefinition = "BIT(1) DEFAULT 1")
    @Builder.Default
    Boolean active = true; // false: đã xóa mềm

    @PrePersist
    public void prePersist() {
        if (this.publicId == null) {
            this.publicId = UUID.randomUUID();
        }
    }
}
