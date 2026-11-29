package com.example.exam_system.features.exam.dto.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamResponse {
    private UUID publicExamId;
    private String title;
    private String examType;
    private Integer duration;
    private String level;
    private String difficulty;
    private String price; // luôn là giá thật của bài thi
    private Boolean isPurchased; // người dùng đã thanh toán bài thi (đơn PAID, còn hiệu lực)
    private String discription;
    private Double start;
    private String userCount;
}
