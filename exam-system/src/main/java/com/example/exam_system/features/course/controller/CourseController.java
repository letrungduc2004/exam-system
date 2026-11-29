package com.example.exam_system.features.course.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.course.dto.response.CourseBatchesResponse;
import com.example.exam_system.features.course.dto.response.CourseDetailResponse;
import com.example.exam_system.features.course.dto.response.CourseFieldResponse;
import com.example.exam_system.features.course.dto.response.CourseResponse;
import com.example.exam_system.features.course.dto.response.SyllabusResponse;
import com.example.exam_system.features.course.dto.request.CreateCourseBatchesRequest;
import com.example.exam_system.features.course.dto.request.CreateCourseRequest;
import com.example.exam_system.features.course.dto.request.CreateCourseSyllabusRequest;
import com.example.exam_system.features.course.dto.request.UpdateCourseBatchesRequest;
import com.example.exam_system.features.course.dto.request.UpdateCourseRequest;
import com.example.exam_system.features.course.dto.request.UpdateCourseSyllabusRequest;
import com.example.exam_system.features.course.service.CourseService;
import jakarta.validation.Valid;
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
            @RequestPart(name = "img") MultipartFile img,
            @RequestPart(name = "course") @Valid CreateCourseRequest request) {
        courseService.createCourse(img, request);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Tạo khóa học thành công")
                .build();
        return response;
    }

    @PutMapping("/courses/{publicCourseId}")
    public APIResponse<CourseDetailResponse> updateCourse(
            @PathVariable(name = "publicCourseId") UUID publicCourseId,
            @RequestPart(name = "img", required = false) MultipartFile img,
            @RequestPart(name = "course") @Valid UpdateCourseRequest request) {
        APIResponse<CourseDetailResponse> response = APIResponse.<CourseDetailResponse>builder()
                .code(1000)
                .message("Cập nhật khóa học thành công")
                .data(courseService.updateCourse(publicCourseId, img, request))
                .build();
        return response;
    }

    @DeleteMapping("/course/{publicCourseId}")
    public APIResponse<Void> deleteCourse(@PathVariable(name = "publicCourseId") UUID publicCourseId) {
        courseService.deleteCourse(publicCourseId);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Xóa khóa học thành công")
                .build();
        return response;
    }

    @GetMapping("/course-batches")
    public APIResponse<List<CourseBatchesResponse>> getBatches(@RequestParam(name = "publicCourseId") UUID publicCourseId) {
        APIResponse<List<CourseBatchesResponse>> response = APIResponse.<List<CourseBatchesResponse>>builder()
                .code(1000)
                .message("Danh sách lớp khai giảng")
                .data(courseService.getBatches(publicCourseId))
                .build();
        return response;
    }

    @PostMapping("/course-batches")
    public APIResponse<CourseBatchesResponse> createBatches(@RequestBody @Valid CreateCourseBatchesRequest request) {
        APIResponse<CourseBatchesResponse> response = APIResponse.<CourseBatchesResponse>builder()
                .code(1000)
                .message("Thêm lớp khai giảng thành công")
                .data(courseService.createBatches(request))
                .build();
        return response;
    }

    @PutMapping("/course-batches/{publicBatchesId}")
    public APIResponse<CourseBatchesResponse> updateBatches(@PathVariable(name = "publicBatchesId") UUID publicBatchesId,
                                            @RequestBody @Valid UpdateCourseBatchesRequest request) {
        APIResponse<CourseBatchesResponse> response = APIResponse.<CourseBatchesResponse>builder()
                .code(1000)
                .message("Cập nhật lớp khai giảng thành công")
                .data(courseService.updateBatches(publicBatchesId, request))
                .build();
        return response;
    }

    @DeleteMapping("/course-batches/{publicBatchesId}")
    public APIResponse<Void> deleteBatches(@PathVariable(name = "publicBatchesId") UUID publicBatchesId) {
        courseService.deleteBatches(publicBatchesId);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Xóa lớp khai giảng thành công")
                .build();
        return response;
    }

    @PostMapping("/course-syllabus")
    public APIResponse<SyllabusResponse> createSyllabus(@RequestBody @Valid CreateCourseSyllabusRequest request) {
        APIResponse<SyllabusResponse> response = APIResponse.<SyllabusResponse>builder()
                .code(1000)
                .message("Thêm lộ trình thành công")
                .data(courseService.createSyllabus(request))
                .build();
        return response;
    }

    @PutMapping("/course-syllabus/{publicSyllabusId}")
    public APIResponse<SyllabusResponse> updateSyllabus(@PathVariable(name = "publicSyllabusId") UUID publicSyllabusId,
                                            @RequestBody @Valid UpdateCourseSyllabusRequest request) {
        APIResponse<SyllabusResponse> response = APIResponse.<SyllabusResponse>builder()
                .code(1000)
                .message("Cập nhật lộ trình thành công")
                .data(courseService.updateSyllabus(publicSyllabusId, request))
                .build();
        return response;
    }

    @DeleteMapping("/course-syllabus/{publicSyllabusId}")
    public APIResponse<Void> deleteSyllabus(@PathVariable(name = "publicSyllabusId") UUID publicSyllabusId) {
        courseService.deleteSyllabus(publicSyllabusId);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Xóa lộ trình thành công")
                .build();
        return response;
    }
}
