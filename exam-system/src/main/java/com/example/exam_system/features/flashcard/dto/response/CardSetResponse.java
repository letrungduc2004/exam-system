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

    public CardSetResponse(UUID publicCardSetId, String name, String level, String type, String description) {
        this.publicCardSetId = publicCardSetId;
        this.name = name;
        this.level = level;
        this.type = type;
        this.description = description;
    }
}


