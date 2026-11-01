package com.example.exam_system.features.exam.dto.response;

import com.example.exam_system.features.account.entity.User;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionCommentResponse {
    private String fullName;
    private String content;
}
