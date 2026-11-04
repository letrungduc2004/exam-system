package com.example.exam_system.features.learning.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VocabularyRequest {
    @NotBlank(message = "LEARNING_LEVEL_EMPTY")
    private String level;      // N5, N4, N3
    private String wordType;    // danh từ, động từ...
    @NotBlank(message = "VOCABULARY_HIRAGANA_EMPTY")
    private String hiragana;    // せいかく
    private String kanji;       // 性格
    @NotBlank(message = "LEARNING_MEANING_EMPTY")
    private String meaning;     // Cá tính
    private String example;     // 彼女は明るい性格です
    private String exampleTranslation; // Cô ấy có tính cách vui vẻ
}
