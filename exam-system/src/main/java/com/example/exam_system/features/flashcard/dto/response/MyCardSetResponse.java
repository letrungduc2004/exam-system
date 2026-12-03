package com.example.exam_system.features.flashcard.dto.response;

import lombok.*;

import java.util.UUID;

// Bộ thẻ của chính người dùng, dùng cho modal chọn bộ thẻ khi lưu câu hỏi
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MyCardSetResponse {
    private UUID publicCardSetId;
    private String name;
    private String level;
    private String kind; // VOCAB | QUESTION
    private String description;
    private Long totalCard; // Số thẻ từ vựng hoặc số câu hỏi trong bộ
    private Boolean containsQuestion; // Bộ thẻ đã có câu hỏi đang xem chưa (khi truyền questionId)

    // Dùng cho JPQL constructor expression, containsQuestion gán sau trong service
    public MyCardSetResponse(UUID publicCardSetId, String name, String level, String kind,
                             String description, Long itemCount, Long questionCount) {
        this.publicCardSetId = publicCardSetId;
        this.name = name;
        this.level = level;
        this.kind = kind == null ? "VOCAB" : kind;
        this.description = description;
        this.totalCard = "QUESTION".equals(this.kind) ? questionCount : itemCount;
        this.containsQuestion = false;
    }
}
