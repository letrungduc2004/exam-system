package com.example.exam_system.features.flashcard.dto.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Builder
public class CardItemDetailResponse {
    private UUID cardItemPublicId;
    private String word; // 水
    private String hiragana; // みず
    private String meaning; // Nước
    private String type; // danh từ

    public CardItemDetailResponse(UUID cardItemPublicId, String word, String hiragana, String meaning, String type) {
        this.cardItemPublicId = cardItemPublicId;
        this.word = word;
        this.hiragana = hiragana;
        this.meaning = meaning;
        this.type = type;
    }
}
