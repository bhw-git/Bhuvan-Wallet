package com.payvault.payment.domain;

public record PaymentResult( String paymentId, PaymentState state, String message ){

}