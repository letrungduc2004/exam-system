package com.example.exam_system.features.flashcard.dto.response;

import com.example.exam_system.features.exam.dto.response.OptionFieldResponse;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

// 1 câu hỏi trong màn ôn tập: KHÔNG có đáp án đúng, đáp án được chấm ở server
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardQuestionReviewResponse {
    private UUID publicCardQuestionId;
    private Long questionId;
    private String content;
    private String imageUrl;
    private String partName;
    private String examTitle;
    private List<OptionFieldResponse> options;
    private Integer correctCount;
    private Integer wrongCount;
    private Boolean lastResult;
    private Boolean mastered;
    private LocalDateTime lastReviewedAt;
}
