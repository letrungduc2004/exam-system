package com.example.exam_system.features.learning.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;

@Table(name = "kanji")
@Entity
@Getter
@Setter
public class Kanji {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String level;       // N5, N4, N3
    private String kanjiCharacter;   // 親
    private String sinoVietnamese; // Hán Việt: THÂN
    private String onyomi;      // シン
    private String kunyomi;     // おや

    @OneToMany(mappedBy = "rootKanji", fetch = FetchType.LAZY,
            cascade = {CascadeType.MERGE, CascadeType.PERSIST},
            orphanRemoval = true)
    List<CompoundWord> words = new ArrayList<>();
}
