package com.payvault.wallet.payment.dto;


import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PaymentRequestDto (
    @NotBlank
    @Size
    String transferId,

    @NotNull
    @DecimalMin(value= "0.01")
    @Digits(integer = 12, fraction = 2)
    BigDecimal amount,

    @NotBlank
    @Pattern(regexp = "INR")
    String currency
){
}
