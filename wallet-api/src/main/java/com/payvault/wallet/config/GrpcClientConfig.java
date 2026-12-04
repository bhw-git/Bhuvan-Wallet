package com.payvault.wallet.config;

import com.payvault.payment.grpc.PaymentServiceGrpc;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.ImportGrpcClients;

@Configuration
@ImportGrpcClients(
        target = "static://127.0.0.1:9090",
        types = PaymentServiceGrpc.PaymentServiceBlockingStub.class
)
public class GrpcClientConfig {
}
