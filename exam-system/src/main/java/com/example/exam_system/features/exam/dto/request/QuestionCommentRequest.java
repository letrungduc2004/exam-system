package com.example.exam_system.features.exam.dto.request;

import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.exam.entity.Question;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionCommentRequest {
    private String content;
    private Long questionId;
}
