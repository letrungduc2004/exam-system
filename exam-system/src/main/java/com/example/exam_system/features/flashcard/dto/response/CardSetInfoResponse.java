package com.example.exam_system.features.flashcard.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Builder
public class CardSetInfoResponse {
    private UUID publicCardSetId;
    private String name; // Tên bộ thẻ
    private String level; // N5, N4, N3
    private String type; // hệ thống, student
    private String description; // Mô tả bộ thẻ
    private Long cardSetItem; // Số thẻ bên trong

    public CardSetInfoResponse(UUID publicCardSetId, String name, String level, String type, String description, Long cardSetItem) {
        this.publicCardSetId = publicCardSetId;
        this.name = name;
        this.level = level;
        this.type = type;
        this.description = description;
        this.cardSetItem = cardSetItem;
    }
}
