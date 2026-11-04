package com.example.exam_system.features.news.dto.response;

import jakarta.persistence.Column;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.*;

import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewsResponse {
    private UUID publicNewsId;
    private String category; // Loại news
    private String title; // Tiêu đề
    private String subTitle;
    private Date date; // Ngày đăng bài
    private String readTime;
    private String image; // Hình ảnh
    private Long views;
    private Boolean isHero;
    private Boolean isTrending;
    private Boolean isPopular;

    // Instructor
    private String fullName; // Tác giả
    private String avatar;
}
