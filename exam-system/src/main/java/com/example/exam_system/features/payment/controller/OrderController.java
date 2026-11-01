package com.example.exam_system.features.payment.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.payment.dto.request.OrderRequest;
import com.example.exam_system.features.payment.dto.response.OrderResponse;
import com.example.exam_system.features.payment.dto.response.TransactionResponse;
import com.example.exam_system.features.payment.service.OrderService;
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
@CrossOrigin(origins = "*")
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
}
