package com.example.exam_system.features.payment.service;

import com.example.exam_system.common.enums.OrderStatus;
import com.example.exam_system.common.enums.TimePeriod;
import com.example.exam_system.config.exception.AppException;
import com.example.exam_system.config.exception.ErrorCode;
import com.example.exam_system.features.account.entity.User;
import com.example.exam_system.features.account.service.UserService;
import com.example.exam_system.features.exam.entity.Exam;
import com.example.exam_system.features.exam.service.ExamService;
import com.example.exam_system.features.payment.dto.request.OrderActiveRequest;
import com.example.exam_system.features.payment.dto.request.OrderRequest;
import com.example.exam_system.features.payment.dto.response.AdminTransactionResponse;
import com.example.exam_system.features.payment.dto.response.OrderResponse;
import com.example.exam_system.features.payment.dto.response.TransactionResponse;
import com.example.exam_system.features.payment.entity.Order;
import com.example.exam_system.features.payment.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;
import java.util.HashMap;
import java.time.LocalDate;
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
        User user = userService.findByEmail(authentication.getName());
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
    @PreAuthorize("hasAuthority('PAYMENT_CREATE')")
    public OrderResponse createOrder(OrderRequest request) {
        Exam exam = examService.existingExam(request.getPublicExamId());
        String orderCode = generateOrderCode();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.findByEmail(authentication.getName());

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

    // ADMIN: danh sách toàn bộ giao dịch
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public Page<AdminTransactionResponse> getAllTransaction(String title, OrderStatus status,
                                                            TimePeriod period, Pageable pageable) {
        if (title != null && title.isBlank()) {
            title = null;
        }
        String statusName = status != null ? status.name() : null;
        // Khoảng thời gian [from, to): to luôn là 00:00 ngày mai, period = null -> tất cả thời gian
        LocalDateTime from = null;
        LocalDateTime to = null;
        if (period != null) {
            LocalDate today = LocalDate.now();
            to = today.plusDays(1).atStartOfDay();
            switch (period) {
                case TODAY -> from = today.atStartOfDay();
                case LAST_7_DAYS -> from = today.minusDays(6).atStartOfDay();
                case THIS_MONTH -> from = today.withDayOfMonth(1).atStartOfDay();
            }
        }
        Page<Order> orders = orderRepository.getAllTransaction(title, statusName, from, to, pageable);
        List<AdminTransactionResponse> mapping = new ArrayList<>();
        for (Order o : orders) {
            mapping.add(toAdminTransactionResponse(o));
        }
        return new PageImpl<>(mapping, orders.getPageable(), orders.getTotalElements());
    }

    // ADMIN: khóa / mở hiệu lực bài thi đã mua theo mã giao dịch
    @Transactional(rollbackFor = Exception.class)
    @PreAuthorize("hasAuthority('PAYMENT_UPDATE')")
    public AdminTransactionResponse updateActive(String orderCode, OrderActiveRequest request) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        order.setActive(request.getIsActive());
        return toAdminTransactionResponse(order);
    }

    private AdminTransactionResponse toAdminTransactionResponse(Order o) {
        return AdminTransactionResponse.builder()
                .orderCode(o.getOrderCode())
                .userId(o.getUser().getId())
                .fullName(o.getUser().getFullName())
                .title(o.getExam().getTitle())
                .unitPrice(o.getUnitPrice())
                .status(o.getStatus())
                .paidAt(o.getPaidAt())
                .isActive(o.isActive())
                .build();
    }

    // ===== ADMIN: Dashboard (feature homepage) =====
    // Tổng doanh thu đơn PAID trong khoảng [from, to)
    @PreAuthorize("hasRole('ADMIN')")
    public long getPaidRevenue(LocalDateTime from, LocalDateTime to) {
        Long revenue = orderRepository.sumPaidRevenue(from, to);
        return revenue == null ? 0L : revenue;
    }

    // Doanh thu đơn PAID gom theo ngày thanh toán
    @PreAuthorize("hasRole('ADMIN')")
    public Map<LocalDate, Long> getPaidRevenueByDay(LocalDateTime from, LocalDateTime to) {
        List<Object[]> rows = orderRepository.findPaidAmountsBetween(from, to);
        Map<LocalDate, Long> result = new HashMap<>();
        for (Object[] row : rows) {
            LocalDateTime paidAt = (LocalDateTime) row[0];
            if (paidAt == null) {
                continue;
            }
            Long unitPrice = (Long) row[1];
            long amount = unitPrice == null ? 0L : unitPrice;
            LocalDate day = paidAt.toLocalDate();
            Long current = result.get(day);
            result.put(day, current == null ? amount : current + amount);
        }
        return result;
    }

    // Các đơn PAID mới nhất
    @PreAuthorize("hasRole('ADMIN')")
    public List<AdminTransactionResponse> getLatestPaidOrders(int limit) {
        List<Order> orders = orderRepository.findLatestPaidOrders(PageRequest.of(0, limit));
        List<AdminTransactionResponse> result = new ArrayList<>();
        for (Order o : orders) {
            result.add(toAdminTransactionResponse(o));
        }
        return result;
    }
}
