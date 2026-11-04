package com.example.exam_system.features.exam.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePartRequest {
    @NotNull(message = "PART_ID_EMPTY")
    private Long partId;

    @NotBlank(message = "PART_NAME_EMPTY")
    private String name;

    @NotNull(message = "PART_DURATION_EMPTY")
    @Positive(message = "PART_DURATION_POSITIVE")
    private Integer duration;

    @Valid
    private List<UpdateQuestionRequest> questions;
}
