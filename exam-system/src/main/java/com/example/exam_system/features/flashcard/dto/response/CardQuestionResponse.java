package com.example.exam_system.features.flashcard.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardQuestionResponse {
    private UUID publicCardQuestionId;
    private UUID publicCardSetId;
    private Long questionId;
    private LocalDateTime createdAt;
}
