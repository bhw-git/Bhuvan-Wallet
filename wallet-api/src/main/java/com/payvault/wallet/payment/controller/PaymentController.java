package com.payvault.wallet.payment.controller;

import com.payvault.wallet.payment.dto.PaymentRequestDto;
import com.payvault.wallet.payment.dto.PaymentResponseDto;
import com.payvault.wallet.payment.dto.PaymentStatusDto;
import com.payvault.wallet.payment.service.PaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponseDto> processPayment(
            @RequestHeader("Idempotency-Key")
            @NotBlank
            @Size(max=128)
            String idempotencyKey,

            @Valid @RequestBody
            PaymentRequestDto request){
        return ResponseEntity.ok(
                paymentService.processPayment(
                request, idempotencyKey)
        );
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentStatusDto> getPaymentStatus(
            @PathVariable String paymentId){
        return ResponseEntity.ok(paymentService.getPaymentStatus(paymentId));

    }
}
