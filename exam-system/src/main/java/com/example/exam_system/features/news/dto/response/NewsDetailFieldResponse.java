package com.example.exam_system.features.news.dto.response;

import lombok.*;

@Getter
@Setter

public class NewsDetailFieldResponse {
    // detail
    private String header;
    private String content;

    public NewsDetailFieldResponse(String header, String content) {
        this.header = header;
        this.content = content;
    }
}
