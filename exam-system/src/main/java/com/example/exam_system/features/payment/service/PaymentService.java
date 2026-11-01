package com.example.exam_system.features.payment.service;

import com.example.exam_system.common.enums.OrderStatus;
import com.example.exam_system.configuration.exception.AppException;
import com.example.exam_system.configuration.exception.ErrorCode;
import com.example.exam_system.features.payment.dto.request.SePayWebhookRequest;
import com.example.exam_system.features.payment.entity.Order;
import com.example.exam_system.features.payment.entity.TransactionDetail;
import com.example.exam_system.features.payment.mapper.TransactionMapping;
import com.example.exam_system.features.payment.repository.OrderRepository;
import com.example.exam_system.features.payment.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    @Value("${sepay.webhook.api-key}")
    private String expectedApiKey;
    private final TransactionRepository transactionRepository;
    private final OrderRepository orderRepository;
    private final TransactionMapping transactionMapping;

    public void verifyApiKey(String authHeader) {
        if (authHeader == null || authHeader.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing Authorization header");
        }
        String expected = "Apikey " + expectedApiKey;
        // So sánh an toàn, tránh timing attack (MessageDigest = equal)
        boolean matches = MessageDigest.isEqual(
                authHeader.getBytes(StandardCharsets.UTF_8),
                expected.getBytes(StandardCharsets.UTF_8)
        );
        if (!matches) {
            log.error("");
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid API key");
        }
    }

    @Transactional(rollbackFor = DataIntegrityViolationException.class)
    public boolean process(SePayWebhookRequest request) {
        // Kiểm tra Id WebHook Sepay gửi về
        if (transactionRepository.existsById(request.getId())) {
            return true;
        }
        Order order = orderRepository.findByOrderCode(request.getCode()).orElseThrow(()
                -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        TransactionDetail mapping = transactionMapping.toTransaction(request);
        mapping.setOrder(order);
        transactionRepository.save(mapping);
        // Kiểm tra trạng thái giao dịch và số tiền phải khớp
        if (!order.getStatus().equals(OrderStatus.PENDING.name())
                || !request.getTransferAmount().equals(order.getUnitPrice())) {
            throw new AppException(ErrorCode.PAYMENT_INVALID);
        }
        order.setStatus(OrderStatus.PAID.name());
        order.setActive(true);
        order.setPaidAt(LocalDateTime.now());
        return true;
    }
}
