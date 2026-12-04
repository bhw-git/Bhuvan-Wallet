package com.payvault.wallet.auth.dto;

import com.payvault.wallet.wallet.entity.Wallet;
import com.payvault.wallet.wallet.enums.WalletStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record WalletResponse(
        Long id,
        String currency,
        BigDecimal balance,
        WalletStatus status,
        Instant createdAt,
        long version
) {
    public static WalletResponse from(Wallet wallet){
        return new WalletResponse(
                wallet.getId(),
                wallet.getCurrency(),
                wallet.getBalance(),
                wallet.getStatus(),
                wallet.getCreatedAt(),
                wallet.getVersion()
        );
    }
}
