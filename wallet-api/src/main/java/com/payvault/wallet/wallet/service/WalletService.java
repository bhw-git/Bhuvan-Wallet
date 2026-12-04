package com.payvault.wallet.wallet.service;

import com.payvault.wallet.auth.dto.CreateWalletRequest;
import com.payvault.wallet.auth.dto.WalletResponse;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface WalletService {

    @Transactional
    WalletResponse createWallet(Long ownerId, CreateWalletRequest request);

    List<WalletResponse> getMyWallets(Long ownerId);

    WalletResponse getMyWallet(Long ownerId, Long walletId);
}
