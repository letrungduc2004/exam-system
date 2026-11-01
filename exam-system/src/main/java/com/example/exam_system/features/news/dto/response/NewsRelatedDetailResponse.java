package com.example.exam_system.features.news.dto.response;

import lombok.*;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewsRelatedDetailResponse {
    private Long id;
    private String title;
    private Date date;
    private String image;
}
