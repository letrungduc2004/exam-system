package com.example.exam_system.features.learning.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KanjiRequest {
    @NotBlank(message = "LEARNING_LEVEL_EMPTY")
    private String level;      // N5, N4, N3
    @NotBlank(message = "KANJI_CHARACTER_EMPTY")
    private String kanjiCharacter;   // 親
    private String sinoVietnamese; // Hán Việt: THÂN
    private String onyomi;      // シン
    private String kunyomi;     // おや

    // Danh sách các từ kanji liên quan
    @Valid
    private List<CompoundWordRequest> words;
}
