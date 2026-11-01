package com.example.exam_system.features.course.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.course.dto.request.CreateSaleCourseRequest;
import com.example.exam_system.features.course.service.SaleCourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class SaleCourseController {
    private final SaleCourseService saleCourseService;

    @PostMapping("/sales")
    public APIResponse<Void> createSaleInformation(@RequestBody @Valid CreateSaleCourseRequest request) {
        saleCourseService.saleCourseBatches(request);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Đã thêm nguời dùng đăng kí khóa học")
                .build();
        return response;
    }
}
