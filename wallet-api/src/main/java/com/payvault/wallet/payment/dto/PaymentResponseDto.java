package com.payvault.wallet.payment.dto;

public record PaymentResponseDto(
        String paymentId,
        String status,
        String message
) {
}
