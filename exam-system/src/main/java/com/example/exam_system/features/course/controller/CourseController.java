package com.example.exam_system.features.course.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.course.dto.response.CourseDetailResponse;
import com.example.exam_system.features.course.dto.response.CourseFieldResponse;
import com.example.exam_system.features.course.dto.response.CourseResponse;
import com.example.exam_system.features.course.dto.request.CreateCourseRequest;
import com.example.exam_system.features.course.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class CourseController {
    private final CourseService courseService;

    @GetMapping("/courses")
    public APIResponse<List<CourseResponse>> getCourse(@RequestParam(required = false) String title,
                                                       @RequestParam(required = false) String type) {
        APIResponse<List<CourseResponse>> response = APIResponse.<List<CourseResponse>>builder()
                .code(1000)
                .data(courseService.getCourse(title, type))
                .message("danh sách khóa học")
                .build();
        return response;
    }

    @GetMapping("/home-page")
    public APIResponse<List<CourseFieldResponse>> getFieldCourse(@RequestParam(required = false) String type) {
        APIResponse<List<CourseFieldResponse>> response = APIResponse.<List<CourseFieldResponse>>builder()
                .code(1000)
                .data(courseService.getFieldCourse(type))
                .build();
        return response;
    }

    @GetMapping("/courses-detail/{publicCourseId}")
    public APIResponse<CourseDetailResponse> getCourseDetail(@PathVariable(name = "publicCourseId") UUID publicCourseId) {
        APIResponse<CourseDetailResponse> response = APIResponse.<CourseDetailResponse>builder()
                .code(1000)
                .message("chi tiết khóa học")
                .data(courseService.getCourseDetail(publicCourseId))
                .build();
        return response;
    }

    @PostMapping("/courses")
    public APIResponse<Void> createCourse(
            @RequestPart(name = "img", required = false) MultipartFile img,
            @RequestPart(name = "course", required = false) CreateCourseRequest request) {
        courseService.createCourse(img, request);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Tạo khóa học thành công")
                .build();
        return response;
    }
}
