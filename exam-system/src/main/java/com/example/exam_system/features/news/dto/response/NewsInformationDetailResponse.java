package com.example.exam_system.features.news.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewsInformationDetailResponse {
    private Long newsDetailId;
    private String header; // Tiêu đề bài viết
    private String content; // Nội dung bài viết
}
