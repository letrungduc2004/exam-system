package com.example.exam_system.features.learning.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompoundWordRequest {
    @NotBlank(message = "COMPOUND_WORD_KANJI_EMPTY")
    private String kanji;       // 両親
    @NotBlank(message = "LEARNING_MEANING_EMPTY")
    private String meaning;     // Bố mẹ
}
