package com.example.exam_system.features.exam.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

// ADMIN: Cập nhật bài thi kèm phần thi, câu hỏi, đáp án, giải thích
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateExamRequest {
    @NotBlank(message = "EXAM_TITLE_EMPTY")
    private String title;

    @NotBlank(message = "EXAM_TYPE_EMPTY")
    private String examType;

    // BJT: BE luôn gán null
    private String level;

    @NotNull(message = "EXAM_DIFFICULTY_EMPTY")
    @Min(value = 1, message = "EXAM_DIFFICULTY_INVALID")
    @Max(value = 3, message = "EXAM_DIFFICULTY_INVALID")
    private Integer difficulty;

    @NotNull(message = "EXAM_PRICE_EMPTY")
    @PositiveOrZero(message = "EXAM_PRICE_INVALID")
    private Double price;

    private String discription;

    @Valid
    private List<UpdatePartRequest> parts;
}
