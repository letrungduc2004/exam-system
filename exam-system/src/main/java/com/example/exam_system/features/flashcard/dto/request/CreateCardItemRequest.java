package com.example.exam_system.features.flashcard.dto.request;

import jakarta.persistence.Column;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCardItemRequest {
    private String word; // tên từ vựng (từ vựng ở đây có thể chữ hán, hiragana)
    private String sinoVietnamese; // âm hán việt
    private String meaning; // nghĩa tiếng việt
    private String type; // danh, động, tính từ
}
