package com.example.exam_system.features.learning.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Table(name = "kanji")
@Entity
@Getter
@Setter
public class Kanji {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", unique = true, updatable = false, nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID publicId;

    private String level;      // N5, N4, N3
    private String kanjiCharacter;   // 親
    private String sinoVietnamese; // Hán Việt: THÂN
    private String onyomi;      // シン
    private String kunyomi;     // おや

    @OneToMany(mappedBy = "rootKanji", fetch = FetchType.LAZY,
            cascade = {CascadeType.MERGE, CascadeType.PERSIST},
            orphanRemoval = true)
    List<CompoundWord> words = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (this.publicId == null) {
            this.publicId = UUID.randomUUID();
        }
    }
}
