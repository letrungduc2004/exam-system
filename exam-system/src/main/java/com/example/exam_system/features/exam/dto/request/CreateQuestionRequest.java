package com.example.exam_system.features.exam.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateQuestionRequest {
    @NotBlank(message = "QUESTION_CONTENT_EMPTY")
    private String content;

    // FE tự chia đều: maxScore / tổng số câu hỏi
    @NotNull(message = "QUESTION_SCORE_WEIGHT_EMPTY")
    @Positive(message = "QUESTION_SCORE_WEIGHT_POSITIVE")
    private Double scoreWeight;

    // Rỗng -> không tạo lời giải thích
    private String explanation;

    @Valid
    private List<CreateOptionRequest> options;
}
