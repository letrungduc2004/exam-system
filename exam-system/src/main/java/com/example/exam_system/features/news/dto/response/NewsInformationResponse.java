package com.example.exam_system.features.news.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonPropertyOrder({"publicNewsId", "category", "title", "subTitle", "publicInstructorId", "fullName", "readTime", "image", "isHero", "isTrending", "isPopular", "detail"})
public class NewsInformationResponse {
    private UUID publicNewsId;

    @JsonIgnore
    private Long id;

    private String category;
    private String title;
    private String subTitle;
    private UUID publicInstructorId; // Mã tác giả, dùng để gửi lại khi Update
    private String fullName; // Tác giả
    private String readTime; // Thời gian đọc: 5 phút
    private String image; // Link ảnh

    // Vị trí hiển thị
    private Boolean isHero; // Cờ dành cho Banner Spotlight chính (Cột trái 7 cột)
    private Boolean isTrending; // Cờ dành cho Danh sách Xu hướng (Cột phải 5 cột)
    private Boolean isPopular; // Cờ dành cho Widget Đọc nhiều nhất ở Sidebar

    // Detail
    private List<NewsInformationDetailResponse> detail;

    public NewsInformationResponse(Long id, UUID publicNewsId, String category, String title, String subTitle,
                                   UUID publicInstructorId, String fullName, String readTime, String image,
                                   Boolean isHero, Boolean isTrending, Boolean isPopular) {
        this.id = id;
        this.publicNewsId = publicNewsId;
        this.category = category;
        this.title = title;
        this.subTitle = subTitle;
        this.publicInstructorId = publicInstructorId;
        this.fullName = fullName;
        this.readTime = readTime;
        this.image = image;
        this.isHero = isHero;
        this.isTrending = isTrending;
        this.isPopular = isPopular;
    }
}
