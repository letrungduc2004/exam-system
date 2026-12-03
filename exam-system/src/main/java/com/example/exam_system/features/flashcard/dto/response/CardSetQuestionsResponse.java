package com.example.exam_system.features.flashcard.dto.response;

import lombok.*;

import java.util.List;
import java.util.UUID;

// Bộ thẻ câu hỏi + danh sách câu để ôn (lọc theo mode)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardSetQuestionsResponse {
    private UUID publicCardSetId;
    private String name;
    private String level;
    private String description;
    private String mode;        // all | unmastered
    private Integer total;      // tổng số câu trong bộ
    private Integer masteredCount;
    private List<CardQuestionReviewResponse> items;
}
