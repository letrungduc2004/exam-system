package com.example.exam_system.features.learning.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompoundWordResponse {
    private String kanji ;       // 両親
    private String meaning;      // Bố mẹ
}
