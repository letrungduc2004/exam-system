package com.example.exam_system.features.payment.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.common.enums.OrderStatus;
import com.example.exam_system.common.enums.TimePeriod;
import com.example.exam_system.features.payment.dto.request.OrderActiveRequest;
import com.example.exam_system.features.payment.dto.request.OrderRequest;
import com.example.exam_system.features.payment.dto.response.AdminTransactionResponse;
import com.example.exam_system.features.payment.dto.response.OrderResponse;
import com.example.exam_system.features.payment.dto.response.TransactionResponse;
import com.example.exam_system.features.payment.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // Viết APi lấy ra danh sách khóa học đã thanh toán
    @GetMapping("/order")
    public APIResponse<Page<TransactionResponse>> getTransaction(
            @RequestParam(name = "title", required = false) String title,
            @PageableDefault(page = 0, size = 9, sort = "paidAt", direction = Sort.Direction.ASC) Pageable pageable) {
        APIResponse<Page<TransactionResponse>> apiResponse = APIResponse.<Page<TransactionResponse>>builder()
                .code(1000)
                .data(orderService.getTransaction(title, pageable))
                .build();
        return apiResponse;
    }


    @PostMapping("/order")
    public APIResponse<OrderResponse> createOrder(@RequestBody OrderRequest orderRequest) {
        APIResponse<OrderResponse> apiResponse = APIResponse.<OrderResponse>builder()
                .code(1000)
                .data(orderService.createOrder(orderRequest))
                .build();
        return apiResponse;
    }

    // Kiểm tra trạng thái sau khi thanh toán(2-3s gửi API)
    @GetMapping("/order/{orderCode}/status")
    public APIResponse<String> getOrderStatus(@PathVariable String orderCode) {
        return APIResponse.<String>builder()
                .code(1000)
                .data(orderService.getOrderStatus(orderCode))
                .build();
    }

    // ADMIN: danh sách toàn bộ giao dịch
    @GetMapping("/admin/orders")
    public APIResponse<Page<AdminTransactionResponse>> getAllTransaction(
            @RequestParam(name = "title", required = false) String title,
            @RequestParam(name = "status", required = false) OrderStatus status,
            @RequestParam(name = "period", required = false) TimePeriod period,
            @PageableDefault(page = 0, size = 10, sort = "paidAt", direction = Sort.Direction.DESC) Pageable pageable) {
        APIResponse<Page<AdminTransactionResponse>> apiResponse = APIResponse.<Page<AdminTransactionResponse>>builder()
                .code(1000)
                .message("Danh sách giao dịch")
                .data(orderService.getAllTransaction(title, status, period, pageable))
                .build();
        return apiResponse;
    }

    // ADMIN: khóa (isActive = false) / mở (isActive = true) hiệu lực bài thi đã mua
    @PatchMapping("/admin/orders/{orderCode}/active")
    public APIResponse<AdminTransactionResponse> updateActive(@PathVariable(name = "orderCode") String orderCode,
                                                              @RequestBody @Valid OrderActiveRequest request) {
        APIResponse<AdminTransactionResponse> apiResponse = APIResponse.<AdminTransactionResponse>builder()
                .code(1000)
                .message("Cập nhật hiệu lực giao dịch thành công")
                .data(orderService.updateActive(orderCode, request))
                .build();
        return apiResponse;
    }
}
