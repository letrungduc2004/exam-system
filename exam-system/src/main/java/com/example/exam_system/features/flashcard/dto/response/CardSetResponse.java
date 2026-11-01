package com.example.exam_system.features.flashcard.dto.response;

import jakarta.persistence.Column;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Builder
public class CardSetResponse {
    private Long cardSetId;
    private String name;
    private String level; // N5, N4, N3
    private String type; // hệ thống, student
    private String description;

    public CardSetResponse(Long cardSetId, String name, String level, String type, String description) {
        this.cardSetId = cardSetId;
        this.name = name;
        this.level = level;
        this.type = type;
        this.description = description;
    }
}


