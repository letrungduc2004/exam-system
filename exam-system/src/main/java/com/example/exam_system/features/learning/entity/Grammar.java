package com.example.exam_system.features.learning.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Table(name = "grammar")
@Entity
@Getter
@Setter
public class Grammar {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String level;       // N5, N4, N3
    private String structure;   // N + に対して
    private String meaning;     // Đối với, về phía...
    private String note;        // Phân biệt với 〜にとって (đánh giá đối với ai đó).
    private String example;     // 先生は学生に対して親切です。
    private String exampleTranslation;  // Thầy giáo đối xử với sinh viên rất tử tế
}
