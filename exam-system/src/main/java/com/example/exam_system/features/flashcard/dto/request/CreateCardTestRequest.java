package com.example.exam_system.features.flashcard.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCardTestRequest {
    private Boolean isRemember;
    private Long cardItemId;
}
