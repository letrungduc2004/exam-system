package com.example.exam_system.features.learning.dto.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GrammarResponse {
    private UUID publicGrammarId;
    private String level;       // N5, N4, N3
    private String structure;   // N + に対して
    private String meaning;     // Đối với, về phía...
    private String note;        // Phân biệt với 〜にとって (đánh giá đối với ai đó).
    private String example;     // 先生は学生に対して親切です。
    private String exampleTranslation;  // Thầy giáo đối xử với sinh viên rất tử tế
}
