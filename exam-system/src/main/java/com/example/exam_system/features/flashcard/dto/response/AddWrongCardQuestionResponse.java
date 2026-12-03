package com.example.exam_system.features.flashcard.dto.response;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddWrongCardQuestionResponse {
    private UUID publicCardSetId;
    private Integer added;   // Số câu sai vừa được lưu
    private Integer skipped; // Số câu sai đã có sẵn trong bộ thẻ
}
