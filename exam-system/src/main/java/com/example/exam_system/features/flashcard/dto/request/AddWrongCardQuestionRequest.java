package com.example.exam_system.features.flashcard.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

// Lưu toàn bộ câu sai / bỏ trống của 1 lượt thi vào bộ thẻ câu hỏi
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddWrongCardQuestionRequest {
    @NotNull(message = "EXAM_ATTEMPT_ID_EMPTY")
    private UUID publicAttemptId;
}
