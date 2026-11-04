package com.example.exam_system.features.exam.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateExplanationRequest {
    // null: câu hỏi chưa có giải thích -> BE tạo mới
    private Long explanationId;

    private String explanation;
}
