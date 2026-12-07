package com.autokart.controller;

import com.autokart.dto.BookingResponse;
import com.autokart.dto.PaymentOrderResponse;
import com.autokart.dto.PaymentVerificationRequest;
import com.autokart.service.PaymentService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/orders")
    public ResponseEntity<PaymentOrderResponse> createOrder(Principal principal) {
        return ResponseEntity.status(201).body(paymentService.createOrder(principal.getName()));
    }

    @PostMapping("/verify")
    public ResponseEntity<List<BookingResponse>> verifyPayment(
            Principal principal, @Valid @RequestBody PaymentVerificationRequest request) {
        return ResponseEntity.ok(
                paymentService.verifyPayment(principal.getName(), request));
    }
}
