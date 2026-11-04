package com.example.exam_system.features.exam.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.exam.dto.request.CreateExamRequest;
import com.example.exam_system.features.exam.dto.request.CreatePartRequest;
import com.example.exam_system.features.exam.dto.request.UpdateExamRequest;
import com.example.exam_system.features.exam.dto.response.AdminExamDetailResponse;
import com.example.exam_system.features.exam.dto.response.AdminExamResponse;
import com.example.exam_system.features.exam.service.ExamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class AdminExamController {
    private final ExamService examService;

    @GetMapping("/admin/exams")
    public APIResponse<Page<AdminExamResponse>> getExamForAdmin(
            @PageableDefault(page = 0, size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        APIResponse<Page<AdminExamResponse>> result = APIResponse.<Page<AdminExamResponse>>builder()
                .code(1000)
                .message("Danh sách bài thi")
                .data(examService.getExamForAdmin(pageable))
                .build();
        return result;
    }

    @GetMapping("/admin/exams/{examId}")
    public APIResponse<AdminExamDetailResponse> getExamDetailForAdmin(@PathVariable(name = "examId") UUID publicExamId) {
        APIResponse<AdminExamDetailResponse> result = APIResponse.<AdminExamDetailResponse>builder()
                .code(1000)
                .message("Chi tiết bài thi")
                .data(examService.getExamDetailForAdmin(publicExamId))
                .build();
        return result;
    }

    @PostMapping("/admin/exams")
    public APIResponse<AdminExamDetailResponse> createExamForAdmin(@RequestBody @Valid CreateExamRequest request) {
        APIResponse<AdminExamDetailResponse> result = APIResponse.<AdminExamDetailResponse>builder()
                .code(1000)
                .message("Tạo bài thi thành công")
                .data(examService.createExamForAdmin(request))
                .build();
        return result;
    }

    @PutMapping("/admin/exams/{examId}")
    public APIResponse<AdminExamDetailResponse> updateExamForAdmin(@PathVariable(name = "examId") UUID publicExamId,
                                                                   @RequestBody @Valid UpdateExamRequest request) {
        APIResponse<AdminExamDetailResponse> result = APIResponse.<AdminExamDetailResponse>builder()
                .code(1000)
                .message("Cập nhật bài thi thành công")
                .data(examService.updateExamForAdmin(publicExamId, request))
                .build();
        return result;
    }

    @PostMapping("/admin/exams/{examId}/parts")
    public APIResponse<AdminExamDetailResponse> createPartForAdmin(@PathVariable(name = "examId") UUID publicExamId,
                                                                   @RequestBody @Valid CreatePartRequest request) {
        APIResponse<AdminExamDetailResponse> result = APIResponse.<AdminExamDetailResponse>builder()
                .code(1000)
                .message("Thêm phần thi thành công")
                .data(examService.createPartForAdmin(publicExamId, request))
                .build();
        return result;
    }

    @DeleteMapping("/admin/exams/{examId}/parts/{partId}")
    public APIResponse<AdminExamDetailResponse> deletePartForAdmin(@PathVariable(name = "examId") UUID publicExamId,
                                                                   @PathVariable(name = "partId") Long partId) {
        APIResponse<AdminExamDetailResponse> result = APIResponse.<AdminExamDetailResponse>builder()
                .code(1000)
                .message("Xóa phần thi thành công")
                .data(examService.deletePartForAdmin(publicExamId, partId))
                .build();
        return result;
    }

    @DeleteMapping("/admin/exams/{examId}/questions/{questionId}")
    public APIResponse<AdminExamDetailResponse> deleteQuestionForAdmin(@PathVariable(name = "examId") UUID publicExamId,
                                                                       @PathVariable(name = "questionId") Long questionId) {
        APIResponse<AdminExamDetailResponse> result = APIResponse.<AdminExamDetailResponse>builder()
                .code(1000)
                .message("Xóa câu hỏi thành công")
                .data(examService.deleteQuestionForAdmin(publicExamId, questionId))
                .build();
        return result;
    }
}
