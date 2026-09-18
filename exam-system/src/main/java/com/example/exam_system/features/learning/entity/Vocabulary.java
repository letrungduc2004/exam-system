package com.example.exam_system.features.learning.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;

@Table(name = "vocabulary")
@Entity
@Getter
@Setter
public class Vocabulary {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String level;       // N5, N4, N3
    private String wordType;    // danh từ, động từ...
    private String hiragana;    // せいかく
    private String kanji;       // 性格
    private String meaning;     // Cá tính
    private String example;     // 彼女は明るい性格です
    private String exampleTranslation; // Cô ấy có tính cách vui vẻ
}
