package com.example.exam_system.features.news.dto.response;

import lombok.*;

import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewsRelatedDetailResponse {
    private UUID publicNewsId;
    private String title;
    private Date date;
    private String image;
}
