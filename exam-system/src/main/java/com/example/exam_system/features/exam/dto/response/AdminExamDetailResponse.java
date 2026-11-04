package com.example.exam_system.features.exam.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

// Chi tiết bài thi cho Admin (màn hình cập nhật)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminExamDetailResponse {
    private UUID publicExamId;
    private String title;
    private String examType;
    private String level; // BJT: null
    private Integer difficulty; // 1 khó, 2 trung bình, 3 dễ
    private Double price;
    private String discription;
    private List<AdminPartResponse> parts;

    public AdminExamDetailResponse(UUID publicExamId, String title, String examType, String level,
                                   Integer difficulty, Double price, String discription) {
        this.publicExamId = publicExamId;
        this.title = title;
        this.examType = examType;
        this.level = level;
        this.difficulty = difficulty;
        this.price = price;
        this.discription = discription;
    }
}
