package com.example.exam_system.features.news.dto.response;

import com.example.exam_system.features.account.dto.response.InstructorFieldResponse;
import com.example.exam_system.features.account.dto.response.InstructorResponse;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.persistence.Column;
import lombok.*;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonPropertyOrder({"publicNewsId", "category", "title", "subTitle", "date", "readTime", "image", "views", "header", "content", "instructorResponse", "related", "comment"})
public class NewsDetailResponse {
    // news
    private UUID publicNewsId;

    @JsonIgnore
    private Long id;

    private String category;
    private String title;
    private String subTitle;
    private Date date;
    private String readTime;
    private String image;
    private Long views;

    // Instructor
    private InstructorFieldResponse instructorResponse;
    // Detail
    List<NewsDetailFieldResponse> detail;
    // related news
    private List<NewsRelatedDetailResponse> related;
    // Comment
    private List<NewsCommentDetailResponse> comment;

    @JsonIgnore
    private Long instructorId;

    public NewsDetailResponse(Long id, UUID publicNewsId, String category, String title, String subTitle, Date date, String readTime, String image, Long views, Long instructorId) {
        this.id = id;
        this.publicNewsId = publicNewsId;
        this.category = category;
        this.title = title;
        this.subTitle = subTitle;
        this.date = date;
        this.readTime = readTime;
        this.image = image;
        this.views = views;
        this.instructorId = instructorId;
    }

}
