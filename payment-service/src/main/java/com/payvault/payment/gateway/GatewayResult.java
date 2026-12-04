package com.payvault.payment.gateway;

public record GatewayResult(Outcome outcome, String gatewayReference, String message){
    public enum Outcome{
        APPROVED,
        DECLINED
    }
}