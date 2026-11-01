package com.example.exam_system.features.flashcard.dto.response;

import jakarta.persistence.Column;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Builder
public class CardItemResponse {
    private UUID publicCardItemId;
    private String word;
    private String sinoVietnamese; // âm hán việt
    private String meaning; // nghĩa tiếng việt
    private String type; // danh, động, tính từ

    public CardItemResponse(UUID publicCardItemId, String word, String sinoVietnamese, String meaning, String type) {
        this.publicCardItemId = publicCardItemId;
        this.word = word;
        this.sinoVietnamese = sinoVietnamese;
        this.meaning = meaning;
        this.type = type;
    }
}
