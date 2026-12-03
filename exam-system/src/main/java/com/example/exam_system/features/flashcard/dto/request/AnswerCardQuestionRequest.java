package com.example.exam_system.features.flashcard.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

// Trả lời 1 thẻ câu hỏi khi ôn tập
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnswerCardQuestionRequest {
    @NotNull(message = "OPTION_ID_EMPTY")
    private Long optionId;
}
