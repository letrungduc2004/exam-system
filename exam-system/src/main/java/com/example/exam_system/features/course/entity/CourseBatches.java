package com.example.exam_system.features.course.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Date;

@Table(name = "course_batches")
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CourseBatches {
    // Lịch học của các khóa học
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "title", nullable = false)
    String title; // Lớp N3 - K15

    @Column(nullable = false)
    Date start; // khai giảng 20/09

    @Column(nullable = false)
    String schedule; // Tối 3,5,7 - (19:30 - 21:30)

    @Column(name = "max_size", nullable = false)
    Long maxSize;

    @Column(name = "current_size", nullable = false)
    Long currentSize;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    Course course;
}
