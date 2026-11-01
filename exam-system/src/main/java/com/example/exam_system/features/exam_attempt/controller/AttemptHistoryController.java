package com.example.exam_system.features.exam_attempt.controller;

import com.cloudinary.Api;
import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.exam.dto.request.QuestionCommentRequest;
import com.example.exam_system.features.exam.dto.response.QuestionCommentResponse;
import com.example.exam_system.features.exam_attempt.dto.request.AIChatRequest;
import com.example.exam_system.features.exam_attempt.dto.response.AttemptDetailResponse;
import com.example.exam_system.features.exam_attempt.dto.response.AttemptHistoryResponse;
import com.example.exam_system.features.exam_attempt.service.AttemptHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class AttemptHistoryController {
    private final AttemptHistoryService examHistoryService;

    @GetMapping("/attempt-history")
    public APIResponse<Page<AttemptHistoryResponse>> getAttemptHistory(
            @PageableDefault(page = 0, size = 10, sort = "startTime", direction = Sort.Direction.DESC) Pageable pageable) {
        APIResponse<Page<AttemptHistoryResponse>> response = APIResponse.<Page<AttemptHistoryResponse>>builder()
                .code(1000)
                .data(examHistoryService.getAttemptHistory(pageable))
                .build();
        return response;
    }

    @GetMapping("/attempt-history/details/{publicAttemptId}")
    public APIResponse<AttemptDetailResponse> getAttemptDetailHistory(@PathVariable(value = "publicAttemptId") UUID publicAttemptId) {
        APIResponse<AttemptDetailResponse> response = APIResponse.<AttemptDetailResponse>builder()
                .code(1000)
                .data(examHistoryService.getDetailAttemptHistory(publicAttemptId))
                .build();
        return response;
    }

    //AI Model Chat
    @PostMapping("/ai-chat")
    public APIResponse<String> AIChatClient(@RequestBody AIChatRequest request) {
        APIResponse<String> response = APIResponse.<String>builder()
                .code(1000)
                .data(examHistoryService.AIChatClient(request))
                .build();
        return response;
    }

    //Comment
    @GetMapping("/exam-history/comment/{questionId}")
    public APIResponse<List<QuestionCommentResponse>> getComment(@PathVariable(name = "questionId") Long questionId) {
        APIResponse<List<QuestionCommentResponse>> response = APIResponse.<List<QuestionCommentResponse>>builder()
                .code(1000)
                .data(examHistoryService.getAllComment(questionId))
                .build();
        return response;
    }

    // Save Question
    @PostMapping("/exam-history/comment")
    public APIResponse<Void> createQuestionComment(@RequestBody QuestionCommentRequest request) {
        examHistoryService.saveQuestionComment(request);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Đã lưu câu hỏi thành công ")
                .build();
        return response;
    }

    // Report
    @PostMapping("/exam-history/report")
    public APIResponse<Void> createReportQuestion(@RequestBody QuestionCommentRequest request) {
        examHistoryService.createReportQuestion(request);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Đã lưu báo cáo thành công")
                .build();
        return response;
    }
}
