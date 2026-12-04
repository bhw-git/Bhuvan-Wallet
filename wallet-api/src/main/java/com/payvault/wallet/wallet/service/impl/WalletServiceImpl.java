package com.payvault.wallet.wallet.service.impl;

import com.payvault.wallet.auth.dto.CreateWalletRequest;
import com.payvault.wallet.auth.dto.WalletResponse;
import com.payvault.wallet.exception.AccountDisabledException;
import com.payvault.wallet.exception.ResourceNotFoundException;
import com.payvault.wallet.exception.WalletAlreadyExistsException;
import com.payvault.wallet.user.entity.AppUser;
import com.payvault.wallet.user.enums.UserStatus;
import com.payvault.wallet.user.repository.AppUserRepository;
import com.payvault.wallet.wallet.entity.Wallet;
import com.payvault.wallet.wallet.service.WalletService;
import com.payvault.wallet.wallet.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class WalletServiceImpl implements WalletService {
    private final WalletRepository walletRepository;
    private final AppUserRepository userRepository;

    public WalletServiceImpl(WalletRepository walletRepository, AppUserRepository userRepository) {
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
    }
    @Transactional
    @Override
    public WalletResponse createWallet(
            Long ownerId,
            CreateWalletRequest request) {

        AppUser owner = userRepository.findById(ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (owner.getStatus() != UserStatus.ACTIVE) {
            throw new AccountDisabledException();
        }

        String currency =
                request.currency().trim().toUpperCase(Locale.ROOT);

        if (walletRepository.existsByOwner_IdAndCurrency(
                ownerId, currency)) {

            throw new WalletAlreadyExistsException();
        }

        Wallet wallet = new Wallet(owner, currency);

        return WalletResponse.from(walletRepository.save(wallet));
    }

    @Override
    @Transactional(readOnly = true)
    public List<WalletResponse> getMyWallets(Long ownerId) {

        return walletRepository
                .findAllByOwner_IdOrderByCreatedAtDesc(ownerId)
                .stream()
                .map(WalletResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public WalletResponse getMyWallet(
            Long ownerId,
            Long walletId) {

        Wallet wallet = walletRepository
                .findByIdAndOwner_Id(walletId, ownerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Wallet not found"));

        return WalletResponse.from(wallet);
    }
}
