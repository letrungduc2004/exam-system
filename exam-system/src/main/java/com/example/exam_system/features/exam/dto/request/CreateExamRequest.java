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
// ADMIN: Tạo bài thi kèm phần thi, câu hỏi, đáp án, giải thích
// maxScore, totalQuestion, duration do BE tự tính
public class CreateExamRequest {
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

    @NotEmpty(message = "EXAM_PARTS_EMPTY")
    @Valid
    private List<CreateExamPartRequest> parts;
}
