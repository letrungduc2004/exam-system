package com.example.exam_system.features.course.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.course.dto.request.CreateSaleCourseRequest;
import com.example.exam_system.features.course.dto.request.UpdateSaleCourseRequest;
import com.example.exam_system.features.course.dto.response.SaleDetailResponse;
import com.example.exam_system.features.course.dto.response.SaleResponse;
import com.example.exam_system.features.course.service.SaleCourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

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

    // Danh sách sales đăng kí tư vấn
    @GetMapping("/sales")
    public APIResponse<Page<SaleResponse>> getSaleInformation(@RequestParam(required = false) String customerName,
                                                @RequestParam(required = false) String status,
                                                Pageable pageable) {
        APIResponse<Page<SaleResponse>> response = APIResponse.<Page<SaleResponse>>builder()
                .code(1000)
                .message("Danh sách khách hàng cần tư vấn")
                .data(saleCourseService.getSaleInformation(customerName, status, pageable))
                .build();
        return response;
    }


    // Chi tiết thông tin khách hàng cần tư vấn
    @GetMapping("/sales/details/{salesId}")
    public APIResponse<SaleDetailResponse> getSaleDetailInfor(@PathVariable(name = "salesId") UUID salesId) {
        APIResponse<SaleDetailResponse> response = APIResponse.<SaleDetailResponse>builder()
                .code(1000)
                .message("Chi tiết thông tin khách hàng cần tư vấn")
                .data(saleCourseService.getSaleDetail(salesId))
                .build();
        return response;
    }

    // Cập nhật trạng thái tư vấn, nhu cầu học viên, ghi chú cuộc gọi
    @PutMapping("/sales/details/{salesId}")
    public APIResponse<Void> updateSaleInformation(@PathVariable(name = "salesId") UUID salesId,
                                                   @RequestBody @Valid UpdateSaleCourseRequest request) {
        saleCourseService.updateSaleInformation(salesId, request);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("Cập nhật thông tin tư vấn thành công")
                .build();
        return response;
    }
}
