package com.example.exam_system.features.exam.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

// Thông tin bài thi hiển thị ở bảng quản lý của Admin
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminExamResponse {
    private UUID publicExamId;
    private String title;
    private String examType;
    private String level; // BJT: null
    private Integer duration;
    private Long maxScore;
    private Long totalPart;
    private Long totalQuestion;
}
