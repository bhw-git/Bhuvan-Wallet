package com.payvault.payment.gateway;

import com.payvault.payment.exception.GatewayUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.UUID;

@Component
public class MockPaymentGateway{
    private final String simulationMode;
    private final long timeoutDelayMs;

    public MockPaymentGateway(@Value("${payvault.gateway.simulation-mode:SUCCESS}") String simulationMode,
                              @Value("${payvault.gateway.timeout-delay-ms:5000}") long timeoutDelayMs){
        this.simulationMode = simulationMode.toUpperCase(Locale.ROOT);
        this.timeoutDelayMs = timeoutDelayMs;
    }
    public GatewayResult charge(BigDecimal amount, String currency, String idempotencyKey){
        return switch(simulationMode){
            case "SUCCESS" -> approved();
            case "DECLINED" -> new GatewayResult(GatewayResult.Outcome.DECLINED, null, "Mock gateway declined the payment");
            case "TIMEOUT" -> simulateSlowApproval();
            case "UNAVAILABLE" -> throw new GatewayUnavailableException("Mock gateway is unavailable");
            default -> throw new IllegalStateException("Unsupported gateway simulation mode: " + simulationMode);
        };
    }

    private GatewayResult approved(){
        return new GatewayResult(GatewayResult.Outcome.APPROVED, "gw_" + UUID.randomUUID(), "Payment approved by mock gateway");
    }

    private GatewayResult simulateSlowApproval() {
        try{
            Thread.sleep(timeoutDelayMs);
            return approved();
        } catch (InterruptedException exception){
            Thread.currentThread().interrupt();
            throw new GatewayUnavailableException("Gateway simulation was interrupted", exception);
        }
    }
}