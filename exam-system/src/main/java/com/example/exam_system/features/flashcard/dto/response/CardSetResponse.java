package com.example.exam_system.features.flashcard.dto.response;

import jakarta.persistence.Column;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Builder
public class CardSetResponse {
    private UUID publicCardSetId;
    private String name;
    private String level; // N5, N4, N3
    private String type; // hệ thống, student
    private String description;
    private String kind; // VOCAB | QUESTION (dữ liệu cũ kind null coi là VOCAB)
    private Long totalQuestions; // Số câu trong bộ thẻ câu hỏi (bộ từ vựng luôn = 0)
    private Long masteredCount; // Số câu đã thuộc

    public CardSetResponse(UUID publicCardSetId, String name, String level, String type, String description) {
        this(publicCardSetId, name, level, type, description, "VOCAB");
    }

    public CardSetResponse(UUID publicCardSetId, String name, String level, String type, String description, String kind) {
        this(publicCardSetId, name, level, type, description, kind, 0L, 0L);
    }

    public CardSetResponse(UUID publicCardSetId, String name, String level, String type, String description, String kind,
                           Long totalQuestions, Long masteredCount) {
        this.publicCardSetId = publicCardSetId;
        this.name = name;
        this.level = level;
        this.type = type;
        this.description = description;
        this.kind = kind == null ? "VOCAB" : kind;
        this.totalQuestions = totalQuestions == null ? 0L : totalQuestions;
        this.masteredCount = masteredCount == null ? 0L : masteredCount;
    }
}


