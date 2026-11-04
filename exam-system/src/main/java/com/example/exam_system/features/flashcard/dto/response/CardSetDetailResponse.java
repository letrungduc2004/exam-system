package com.example.exam_system.features.flashcard.dto.response;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardSetDetailResponse {
    private UUID publicCardSetId;
    private String name; // Tên bộ thẻ
    private String level; // N5, N4, N3
    private String type; // hệ thống, student
    private String description; // Mô tả bộ thẻ

    private List<CardItemDetailResponse> itemList;
}
