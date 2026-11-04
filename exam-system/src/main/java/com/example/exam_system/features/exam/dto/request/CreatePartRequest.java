package com.example.exam_system.features.exam.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePartRequest {
    @NotBlank(message = "PART_NAME_EMPTY")
    private String name;

    @NotNull(message = "PART_DURATION_EMPTY")
    @Positive(message = "PART_DURATION_POSITIVE")
    private Integer duration;
}
