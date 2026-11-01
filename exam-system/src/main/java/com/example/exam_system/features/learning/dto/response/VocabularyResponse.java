package com.example.exam_system.features.learning.dto.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VocabularyResponse {
    private UUID publicVocabularyId;
    private String level;       // N5, N4, N3
    private String wordType;    // danh từ, động từ...
    private String hiragana;    // せいかく
    private String kanji;       // 性格
    private String meaning;     // Cá tính
    private String example;     // 彼女は明るい性格です
    private String exampleTranslation; // Cô ấy có tính cách vui vẻ
}
