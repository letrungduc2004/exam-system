package com.example.exam_system.features.flashcard.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateCardSetRequest {
    @NotNull(message = "CARD_SET_ID_EMPTY")
    private UUID publicCardSetId; // bộ thẻ cần cập nhật

    @NotBlank(message = "CARD_SET_NAME_EMPTY")
    @Size(max = 255, message = "FLASHCARD_FIELD_TOO_LONG")
    private String name; // Tên bộ thẻ

    @NotBlank(message = "CARD_SET_LEVEL_EMPTY")
    @Pattern(regexp = "^N[1-5]$", message = "CARD_SET_LEVEL_INVALID")
    private String level; // N5, N4, N3

    @Size(max = 255, message = "FLASHCARD_FIELD_TOO_LONG")
    private String description; // mô tả bộ thẻ, không bắt buộc

    // Chỉ cập nhật thẻ đã có, không gửi thì giữ nguyên các thẻ
    @Valid
    private List<CardItemRequest> itemList;
}
