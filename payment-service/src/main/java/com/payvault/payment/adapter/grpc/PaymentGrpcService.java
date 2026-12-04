package com.payvault.payment.adapter.grpc;

import com.payvault.payment.domain.PaymentResult;
import com.payvault.payment.exception.GatewayUnavailableException;
import com.payvault.payment.exception.IdempotencyConflictException;
import com.payvault.payment.service.PaymentProcessingService;
import com.payvault.payment.domain.PaymentState;
import com.payvault.payment.grpc.*;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
public class PaymentGrpcService extends PaymentServiceGrpc.PaymentServiceImplBase{
    private static final Logger log = LoggerFactory.getLogger(PaymentGrpcService.class);
    private final PaymentProcessingService paymentService;
    public PaymentGrpcService(PaymentProcessingService paymentService){
        this.paymentService = paymentService;
    }
    @Override
    public void processPayment(ProcessPaymentRequest request, StreamObserver<ProcessPaymentResponse> observer){
        try{
            PaymentResult result = paymentService.processPayment(request.getTransferId(), request.getIdempotencyKey(), request.getAmount(), request.getCurrency());
            ProcessPaymentResponse response = ProcessPaymentResponse
                    .newBuilder()
                    .setPaymentId(result.paymentId())
                    .setStatus(toProtoStatus(result.state()))
                    .setMessage(result.message()).build();
            observer.onNext(response);
            observer.onCompleted();
        } catch(IdempotencyConflictException e){
            observer.onError(Status.ALREADY_EXISTS.withDescription(e.getMessage()).asRuntimeException());
        } catch(IllegalArgumentException e){
            observer.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch(GatewayUnavailableException e){
            observer.onError(Status.UNAVAILABLE.withDescription("Payment gateway is unavailable").asRuntimeException());
        } catch(Exception e){
            log.error("Unexpected payment processing error", e);
            observer.onError(Status.INTERNAL.withDescription("Unexpected payment service error").asRuntimeException());
        }
    }

    @Override
    public void getPaymentStatus(GetPaymentStatusRequest request, StreamObserver<GetPaymentStatusResponse> observer){
        try{
            if(request.getPaymentId().isBlank()){
                throw new IllegalArgumentException("Payment is required");
            }
            PaymentResult result = paymentService.findByPaymentId(request.getPaymentId()).orElseThrow(() -> Status.NOT_FOUND.withDescription("Payment not found").asRuntimeException());
            GetPaymentStatusResponse response = GetPaymentStatusResponse
                    .newBuilder()
                    .setPaymentId(result.paymentId())
                    .setStatus(toProtoStatus(result.state()))
                    .build();
            observer.onNext(response);
            observer.onCompleted();
        } catch(IllegalArgumentException e){
            observer.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch(io.grpc.StatusRuntimeException e){
            observer.onError(e);
        } catch(Exception e){
            log.error("Could not retrieve payment status", e);
            observer.onError(Status.INTERNAL.withDescription("Could not retrieve payment status").asRuntimeException());
        }
    }

    private PaymentStatus toProtoStatus(PaymentState state){
        return switch(state){
            case SUCCEEDED -> PaymentStatus.PAYMENT_STATUS_SUCCEEDED;
            case DECLINED -> PaymentStatus.PAYMENT_STATUS_DECLINED;
        };
    }
}