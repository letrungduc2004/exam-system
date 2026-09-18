package com.example.exam_system.features.news.dto.request;

import jakarta.persistence.Column;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateNews {
    private String category;
    private String title;
    private String subTitle;
    private Data date;
    private String readTime; // Thời gian đọc: 5 phút
    private Long views; //  "6.9k"
    private Boolean isHero;
    private Boolean isTrending;
    private Boolean isPopular;

    private Long instructorId;
}
