package com.example.exam_system.features.flashcard.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

// Tạo bộ thẻ câu hỏi rỗng (kind = QUESTION), câu hỏi được thêm sau từ trang chi tiết lịch sử thi
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateQuestionCardSetRequest {
    @NotBlank(message = "CARD_SET_NAME_EMPTY")
    @Size(max = 255, message = "FLASHCARD_FIELD_TOO_LONG")
    private String name;

    @NotBlank(message = "CARD_SET_LEVEL_EMPTY")
    @Pattern(regexp = "^N[1-5]$", message = "CARD_SET_LEVEL_INVALID")
    private String level;

    @Size(max = 255, message = "FLASHCARD_FIELD_TOO_LONG")
    private String description;
}
