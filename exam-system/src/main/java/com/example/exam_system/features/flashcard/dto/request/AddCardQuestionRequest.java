package com.example.exam_system.features.flashcard.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

// Lưu 1 câu hỏi của lượt thi vào bộ thẻ câu hỏi
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddCardQuestionRequest {
    @NotNull(message = "QUESTION_ID_EMPTY")
    private Long questionId;

    // Lượt thi chứa câu hỏi: dùng để kiểm tra quyền và ghi lại đáp án đã chọn lúc thi
    @NotNull(message = "EXAM_ATTEMPT_ID_EMPTY")
    private UUID publicAttemptId;
}
