package com.example.exam_system.features.learning.dto.response;

import lombok.*;

import java.util.UUID;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KanjiResponse {
    private UUID publicKanjiId;

    private String level;       // N5, N4, N3
    private String kanjiCharacter;   // 親
    private String sinoVietnamese; // Hán Việt: THÂN
    private String onyomi;      // シン
    private String kunyomi;     // おや
    private List<CompoundWordResponse> wordResponse;
}
