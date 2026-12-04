package com.payvault.wallet.payment.dto;

public record PaymentStatusDto(
        String paymentId,
        String status
) {
}
