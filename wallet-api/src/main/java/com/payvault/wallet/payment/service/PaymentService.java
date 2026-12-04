package com.payvault.wallet.payment.service;

import com.payvault.wallet.payment.dto.PaymentRequestDto;
import com.payvault.wallet.payment.dto.PaymentResponseDto;
import com.payvault.wallet.payment.dto.PaymentStatusDto;
import com.payvault.wallet.payment.grpc.PaymentGrpcClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentGrpcClient paymentGrpcClient;

    public PaymentResponseDto processPayment(PaymentRequestDto request, String idempotencyKey){

        var response = paymentGrpcClient.processPayment(
                request.transferId(),
                idempotencyKey,
                request.amount(),
                request.currency()
        );

        return new PaymentResponseDto(
                response.getPaymentId(),
                response.getStatus().name(),
                response.getMessage()
        );
    }

    public PaymentStatusDto getPaymentStatus(String paymentId){
        var response = paymentGrpcClient.getPaymentStatus(paymentId);
        return new PaymentStatusDto(
                response.getPaymentId(),
                response.getStatus().name()
        );
    }
}
