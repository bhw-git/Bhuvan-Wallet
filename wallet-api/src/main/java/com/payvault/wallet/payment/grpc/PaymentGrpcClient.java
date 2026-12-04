package com.payvault.wallet.payment.grpc;

import com.payvault.payment.grpc.GetPaymentStatusRequest;
import com.payvault.payment.grpc.GetPaymentStatusResponse;
import com.payvault.payment.grpc.PaymentServiceGrpc;
import com.payvault.payment.grpc.ProcessPaymentRequest;
import com.payvault.payment.grpc.ProcessPaymentResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

@Component
public class PaymentGrpcClient {

    private final PaymentServiceGrpc.PaymentServiceBlockingStub stub;
    private final long deadlineMs;

    public PaymentGrpcClient(
            PaymentServiceGrpc.PaymentServiceBlockingStub stub,
            @Value("${payvault.payment.grpc.deadline-ms:3000}")
            long deadlineMs) {

        this.stub = stub;
        this.deadlineMs = deadlineMs;
    }

    public ProcessPaymentResponse processPayment(
            String transferId,
            String idempotencyKey,
            BigDecimal amount,
            String currency) {

        ProcessPaymentRequest request =
                ProcessPaymentRequest.newBuilder()
                        .setTransferId(transferId)
                        .setIdempotencyKey(idempotencyKey)
                        .setAmount(amount.toPlainString())
                        .setCurrency(currency)
                        .build();

        return stub
                .withDeadlineAfter(
                        deadlineMs, TimeUnit.MILLISECONDS)
                .processPayment(request);
    }

    public GetPaymentStatusResponse getPaymentStatus(
            String paymentId) {

        GetPaymentStatusRequest request =
                GetPaymentStatusRequest.newBuilder()
                        .setPaymentId(paymentId)
                        .build();

        return stub
                .withDeadlineAfter(
                        deadlineMs, TimeUnit.MILLISECONDS)
                .getPaymentStatus(request);
    }
}