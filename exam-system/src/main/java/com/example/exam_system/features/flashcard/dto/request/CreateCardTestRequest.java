package com.example.exam_system.features.flashcard.dto.request;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCardTestRequest {
    private Boolean isRemember;
    private UUID publicCardItemId;
}
