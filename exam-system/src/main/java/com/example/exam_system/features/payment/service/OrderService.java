package com.example.exam_system.features.payment.service;

import com.example.exam_system.common.enums.OrderStatus;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.exam.entity.Exam;
import com.example.exam_system.features.exam.service.ExamService;
import com.example.exam_system.features.payment.dto.request.OrderRequest;
import com.example.exam_system.features.payment.dto.response.OrderResponse;
import com.example.exam_system.features.payment.dto.response.TransactionResponse;
import com.example.exam_system.features.payment.entity.Order;
import com.example.exam_system.features.payment.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;


@Service
@RequiredArgsConstructor
public class OrderService {

    @Value("${sepay.bank-account}")
    private String bankAccount;

    @Value("${sepay.bank-code}")
    private String bankCode;

    private final OrderRepository orderRepository;
    private final ExamService examService;
    private final UserService userService;

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransaction(String title, Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.findByUserName(authentication.getName());
        if(title != null && title.isEmpty()){
            title = null;
        }
        Page<Order> orders = orderRepository.getInformationOrder(user.getId(), title, pageable);
        List<TransactionResponse> mapping = new ArrayList<>();
        for (Order o : orders) {
            TransactionResponse response = TransactionResponse.builder()
                    .orderCode(o.getOrderCode())
                    .title(o.getExam().getTitle())
                    .paidAt(o.getPaidAt())
                    .unitPrice(o.getUnitPrice())
                    .status(o.getStatus())
                    .build();
            mapping.add(response);
        }
        return new PageImpl<>(mapping, orders.getPageable(), orders.getTotalElements());
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderResponse createOrder(OrderRequest request) {
        Exam exam = examService.existingExam(request.getPublicExamId());
        String orderCode = generateOrderCode();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.findByUserName(authentication.getName());

        Order order = Order.builder()
                .orderCode(orderCode)
                .status(OrderStatus.PENDING.name())
                .unitPrice((long) exam.getPrice().doubleValue())
                .isActive(false)
                .exam(exam)
                .user(user)
                .createdAt(LocalDateTime.now())
                .paidAt(null)
                .build();
        orderRepository.save(order);

        return OrderResponse.builder()
                .orderCode(orderCode)
                .totalPrice(exam.getPrice())
                .qrUrl(buildQrUrl(orderCode, exam.getPrice()))
                .build();
    }

    private String generateOrderCode() {
        String prefix = "DH";
        int length = 9; // random 9 kí tự
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        String code;
        do {
            StringBuilder sb = new StringBuilder(prefix);
            for (int i = 0; i < length; i++) {
                sb.append(chars.charAt(ThreadLocalRandom.current().nextInt(chars.length())));
            }
            code = sb.toString();
        } while (orderRepository.existsByOrderCode(code));
        return code;
    }

    public String buildQrUrl(String orderCode, double amount) {
        // UriComponentsBuilder: xây dựng URL thay thế  nối chuỗi thủ công
        return UriComponentsBuilder.fromUriString("https://qr.sepay.vn/img")
                .queryParam("acc", bankAccount)
                .queryParam("bank", bankCode)
                .queryParam("amount", (long) amount)
                .queryParam("des", orderCode) // Nội dung ck
                .toUriString();
    }

    public String getOrderStatus(String orderCode) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return order.getStatus();
    }
}
