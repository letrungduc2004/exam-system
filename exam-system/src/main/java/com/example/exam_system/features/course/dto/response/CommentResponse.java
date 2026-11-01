package com.example.exam_system.features.course.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentResponse {
    // Comment
    private String userName;
    private String comment;
    private Integer ratingCount;
}
