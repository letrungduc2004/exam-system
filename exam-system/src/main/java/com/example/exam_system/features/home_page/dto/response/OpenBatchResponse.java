package com.example.exam_system.features.home_page.dto.response;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OpenBatchResponse {
    private UUID publicId; // Id lớp
    private UUID coursePublicId; // Id khóa học
    private String title; // Tên lớp
    private String courseTitle; // Tên khóa học
    private String instructorName; // Giảng viên
    private String schedule; // Lịch học
    private LocalDate start; // Ngày khai giảng
    private Long currentSize; // Sĩ số hiện tại
    private Long maxSize; // Sĩ số tối đa
}
