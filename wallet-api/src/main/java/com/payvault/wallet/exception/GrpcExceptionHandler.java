package com.payvault.wallet.exception;

import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@Slf4j
@RestControllerAdvice // --> @ControllerAdvice + @ResponseBody
public class GrpcExceptionHandler {

    @ExceptionHandler(StatusRuntimeException.class)
    public ResponseEntity<Map<String, String>> handleGrpcException(
            StatusRuntimeException exception) {
        log.error(
                "gRPC request failed. Status: {}, Description: {}",
                exception.getStatus().getCode(),
                exception.getStatus().getDescription(),
                exception);
        HttpStatus status = switch (exception.getStatus().getCode()){
            case INVALID_ARGUMENT -> HttpStatus.BAD_REQUEST; //400
            case NOT_FOUND -> HttpStatus.NOT_FOUND; //404
            case ALREADY_EXISTS, ABORTED -> HttpStatus.CONFLICT; //409
            case UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE; //503
            case DEADLINE_EXCEEDED -> HttpStatus.GATEWAY_TIMEOUT; //504
            default -> HttpStatus.BAD_GATEWAY; //502
        };

        String message = switch(exception.getStatus().getCode()){
            case DEADLINE_EXCEEDED -> "Payment outcome is unknown. " + "Verify the status before retrying."; //504
            case UNAVAILABLE -> "Payment service is unavailable. " + "Payment outcome may be unknown.";
            case INVALID_ARGUMENT -> "Invalid payment request.";
            case NOT_FOUND -> "Payment not found.";
            case ALREADY_EXISTS, ABORTED -> "Payment request conflict.";
            default -> "Unable to process payment request.";
        };

        return ResponseEntity.status(status).body(
                Map.of(
                        "error",
                        exception.getStatus().getCode().name(),
                        "message",
                        message
                )
        );
    }
}
