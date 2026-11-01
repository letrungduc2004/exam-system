package com.example.exam_system.features.news.dto.response;

import jakarta.persistence.Column;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewsResponse {
    private Long newsId;;
    private String category;
    private String title;
    private String subTitle;
    private Date date;
    private String readTime;
    private String image;
    private Long views;
    private Boolean isHero;
    private Boolean isTrending;
    private Boolean isPopular;

    // Instructor
    private String fullName;
    private String avatar;
}
