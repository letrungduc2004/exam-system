package com.example.exam_system.features.news.dto.request;

import lombok.*;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateNewsRequest {
    private UUID publicNewsId;
    private String title;
    private String category;// thong-bao, du-hoc-viec-lam, meo-thi
    private String subTitle; // Tóm tắt nội dung
    private Date date; // 2026/04/03
    private String readTime; // Thời gian đọc: 5 phút
    private Long views; //  "6.9k"
    private Boolean isHero;
    private Boolean isTrending;
    private Boolean isPopular;

    // Teacher
    private UUID publicInstructorId;

    // New Details
    private List<UpdateNewsDetailRequest> newDetail;
}
