package com.payvault.wallet.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateWalletRequest(
        @NotBlank
        @Pattern(regexp = "[A-Za-z]{3}",
                message = "Currency must be a three-letter code")
        String currency
){}
