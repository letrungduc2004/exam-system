package com.example.exam_system.features.course.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Table(name = "sale_courses")
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SaleCourses {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "public_id", unique = true, updatable = false, nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    UUID publicId;

    @Column(name = "user_name", nullable = false)
    String userName; // Tên người đăng kí khóa học

    @Column(name = "phone_number", nullable = false, unique = true)
    String phoneNumber;

    // Thời gian tư vấn
    @Column(name = "time_sale", nullable = false)
    String timeSale;

    @Column(name = "description")
    String description;

    @Column(name = "sale")
    String saleStatus; // trạng thái: chờ tư vấn, đã tư vấn, hủy

    @Column(name = "sale_information")
    String saleInformation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    Course course;


    @PrePersist
    public void prePersist() {
        if (this.publicId == null) {
            this.publicId = UUID.randomUUID();
        }
    }
}
