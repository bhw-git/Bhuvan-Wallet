package com.payvault.payment.service;

import com.payvault.payment.domain.PaymentResult;
import com.payvault.payment.domain.PaymentState;
import com.payvault.payment.exception.IdempotencyConflictException;
import com.payvault.payment.gateway.GatewayResult;
import com.payvault.payment.gateway.MockPaymentGateway;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PaymentProcessingService {
    private final MockPaymentGateway mockGateway;
    private final ConcurrentHashMap<String, StoredPayment> idempotencyRecords = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, PaymentResult> paymentsById = new ConcurrentHashMap<>();
    public PaymentProcessingService(MockPaymentGateway mockGateway){
        this.mockGateway = mockGateway;
    }
    public PaymentResult processPayment(String transferId, String idempotencyKey, String amountText, String currencyText){
        requireText(transferId, "transfer_id");
        requireText(idempotencyKey, "idempotency_key");
        requireText(amountText, "amount");
        requireText(currencyText, "currency");
        BigDecimal amount;
        try{
            amount = new BigDecimal(amountText.trim());
        } catch(NumberFormatException e){
            throw new IllegalArgumentException("Amount must be a valid decimal number");
        }
        if(amount.signum() <= 0){
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if(amount.stripTrailingZeros().scale() > 2){
            throw new IllegalArgumentException("Amount cannot have more than two decimal places");
        }
        String transfer = transferId.trim();
        String key = idempotencyKey.trim();
        String currency = currencyText.trim().toUpperCase(Locale.ROOT);
        if(!currency.matches("[A-Z]{3}")){
            throw new IllegalArgumentException("Currency must be a three-letter code");
        }
        String canonicalAmount = amount.stripTrailingZeros().toPlainString();
        String fingerprint = transfer + "|" + canonicalAmount + "|" + currency;
        StoredPayment storedPayment = idempotencyRecords.computeIfAbsent(key, ignored -> executePayment(transfer,key,amount,currency,fingerprint));
        if(!storedPayment.fingerprint().equals(fingerprint)){
            throw new IdempotencyConflictException("Idempotency key was already used with a different request");
        }
        return storedPayment.result();

    }
    private StoredPayment executePayment(String transferId, String idempotencyKey, BigDecimal amount, String currency, String fingerprint){
        GatewayResult gatewayResult = mockGateway.charge(amount, currency, idempotencyKey);
        PaymentState state = gatewayResult.outcome() == GatewayResult.Outcome.APPROVED ? PaymentState.SUCCEEDED : PaymentState.DECLINED;
        PaymentResult result = new PaymentResult("Pay" + UUID.randomUUID(), state, gatewayResult.message());
        paymentsById.put(result.paymentId(), result);
        return new StoredPayment(fingerprint, result);
    }
    public Optional<PaymentResult> findByPaymentId(String paymentId){
        return Optional.ofNullable(paymentsById.get(paymentId));
    }
    private void requireText(String value, String field){
        if(value == null || value.isBlank()){
            throw new IllegalArgumentException(field + " is required");
        }
    }
    private record StoredPayment(String fingerprint, PaymentResult result){

    }
}