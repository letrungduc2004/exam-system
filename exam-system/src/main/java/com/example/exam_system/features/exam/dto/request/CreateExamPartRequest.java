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
public class CreateExamPartRequest {
    @NotBlank(message = "PART_NAME_EMPTY")
    private String name;

    @NotNull(message = "PART_DURATION_EMPTY")
    @Positive(message = "PART_DURATION_POSITIVE")
    private Integer duration;

    // Có thể rỗng: thêm câu hỏi sau bằng API cập nhật
    @Valid
    private List<CreateQuestionRequest> questions;
}
