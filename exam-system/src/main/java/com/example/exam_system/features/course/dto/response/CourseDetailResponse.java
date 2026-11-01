package com.example.exam_system.features.course.dto.response;

import com.example.exam_system.features.account.dto.response.InstructorResponse;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class CourseDetailResponse {
    // courses
    private UUID publicCourseId;

    @JsonIgnore
    private Long id;

    private String title;
    private String type;
    private String img;
    private String schedule; // lịch học (thứ 2, 6, 6)
    private String timeSlot; // giờ học
    private Long size; // sĩ số
    private Double price;

    // Syllabus + Comment + Batches
    private List<SyllabusResponse> syllabusResponse;
    private List<CommentResponse> commentResponse;
    private List<CourseBatchesResponse> batchesResponses;

    // Teacher
    private InstructorResponse instructorResponse;

    @JsonIgnore
    private Long instructorId;

    public CourseDetailResponse(Long id, UUID publicCourseId, String title, String type, String img, String schedule, String timeSlot, Long size, Double price, Long instructorId) {
        this.id = id;
        this.publicCourseId = publicCourseId;
        this.title = title;
        this.type = type;
        this.img = img;
        this.schedule = schedule;
        this.timeSlot = timeSlot;
        this.size = size;
        this.price = price;

        this.instructorId = instructorId;
    }

}
