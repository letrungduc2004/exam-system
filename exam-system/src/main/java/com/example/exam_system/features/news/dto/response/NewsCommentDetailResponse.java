package com.example.exam_system.features.news.dto.response;

import lombok.*;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewsCommentDetailResponse {
    // Comment
    private String fullName;
    private String comment;
    private Date commentdate;
}
