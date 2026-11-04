package com.example.exam_system.features.learning.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GrammarRequest {
    @NotBlank(message = "LEARNING_LEVEL_EMPTY")
    private String level;      // N5, N4, N3
    @NotBlank(message = "GRAMMAR_STRUCTURE_EMPTY")
    private String structure;   // N + に対して
    @NotBlank(message = "LEARNING_MEANING_EMPTY")
    private String meaning;     // Đối với, về phía...
    private String note;        // Phân biệt với 〜にとって (đánh giá đối với ai đó).
    private String example;     // 先生は学生に対して親切です。
    private String exampleTranslation;  // Thầy giáo đối xử với sinh viên rất tử tế
}
