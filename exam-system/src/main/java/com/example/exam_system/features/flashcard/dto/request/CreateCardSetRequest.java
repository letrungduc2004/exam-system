package com.example.exam_system.features.flashcard.dto.request;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCardSetRequest {
    private String name; // Tên bộ thẻ
    private String level; // N5, N4, N3
    private String description; // mô tả bộ thẻ

    private List<CreateCardItemRequest> cardItem;
}
