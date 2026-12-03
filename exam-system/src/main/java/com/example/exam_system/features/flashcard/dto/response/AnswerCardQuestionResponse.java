package com.example.exam_system.features.flashcard.dto.response;

import lombok.*;

import java.util.UUID;

// Kết quả chấm 1 thẻ câu hỏi
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnswerCardQuestionResponse {
    private UUID publicCardQuestionId;
    private Boolean correct;
    private Long selectedOptionId;
    private Long correctOptionId;
    private String explanation;
    private Integer correctCount;
    private Integer wrongCount;
    private Boolean mastered;
}
