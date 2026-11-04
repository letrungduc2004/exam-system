package com.example.exam_system.features.flashcard.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCardSetRequest {
    @NotBlank(message = "CARD_SET_NAME_EMPTY")
    @Size(max = 255, message = "FLASHCARD_FIELD_TOO_LONG")
    private String name; // Tên bộ thẻ

    @NotBlank(message = "CARD_SET_LEVEL_EMPTY")
    @Pattern(regexp = "^N[1-5]$", message = "CARD_SET_LEVEL_INVALID")
    private String level; // N5, N4, N3

    @Size(max = 255, message = "FLASHCARD_FIELD_TOO_LONG")
    private String description; // mô tả bộ thẻ, không bắt buộc

    @NotEmpty(message = "CARD_ITEM_LIST_EMPTY")
    @Valid
    private List<CreateCardItemRequest> cardItem;
}
