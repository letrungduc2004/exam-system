package com.example.exam_system.features.payment.controller;

import com.example.exam_system.common.dto.APIResponse;
import com.example.exam_system.features.payment.dto.request.SePayWebhookRequest;
import com.example.exam_system.features.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping("/payments")
    public APIResponse<Void> sepay(@RequestBody SePayWebhookRequest webhookRequest,
                 @RequestHeader(value = "Authorization", required = false) String authHeader) {
        paymentService.verifyApiKey(authHeader);
        paymentService.process(webhookRequest);
        APIResponse<Void> response = APIResponse.<Void>builder()
                .code(1000)
                .message("success")
                .build();
        return response;
    }
}
