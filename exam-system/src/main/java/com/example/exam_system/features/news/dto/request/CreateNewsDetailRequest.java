package com.example.exam_system.features.news.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateNewsDetailRequest {
    private String header;
    private String content;
}
