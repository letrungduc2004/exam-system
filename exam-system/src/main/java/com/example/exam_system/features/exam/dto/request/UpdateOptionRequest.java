package com.example.exam_system.features.exam.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateOptionRequest {
    // null -> đáp án của câu hỏi mới
    private Long optionId;

    @NotBlank(message = "OPTION_CONTENT_EMPTY")
    private String content;

    @NotNull(message = "OPTION_IS_CORRECT_EMPTY")
    private Boolean isCorrect;
}
