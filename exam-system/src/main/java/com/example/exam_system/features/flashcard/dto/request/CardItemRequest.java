package com.example.exam_system.features.flashcard.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardItemRequest {
    @NotNull(message = "CARD_ITEM_ID_EMPTY")
    private UUID cardItemPublicId; // thẻ cần cập nhật

    @NotBlank(message = "CARD_ITEM_WORD_EMPTY")
    @Size(max = 255, message = "FLASHCARD_FIELD_TOO_LONG")
    private String word; // tên từ vựng (từ vựng ở đây có thể chữ hán, hiragana)

    @NotBlank(message = "CARD_ITEM_HIRAGANA_EMPTY")
    @Size(max = 255, message = "FLASHCARD_FIELD_TOO_LONG")
    private String hiragana; // cách đọc

    @NotBlank(message = "CARD_ITEM_MEANING_EMPTY")
    @Size(max = 255, message = "FLASHCARD_FIELD_TOO_LONG")
    private String meaning; // nghĩa tiếng việt

    @NotBlank(message = "CARD_ITEM_TYPE_EMPTY")
    @Size(max = 255, message = "FLASHCARD_FIELD_TOO_LONG")
    private String type; // danh, động, tính từ
}
