package com.payvault.wallet.wallet.repository;

import com.payvault.wallet.wallet.entity.Wallet;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
    // Retrieve all wallets belonging to a user.
    List<Wallet> findAllByOwner_IdOrderByCreatedAtDesc(Long ownderId);

    // Retrieve a wallet only if it belongs to the specified user.
    Optional<Wallet> findByIdAndOwner_Id(Long walletId, Long ownerId);

    // Find a user's wallet for a particular currency.
    Optional<Wallet> findByOwner_IdAndCurrency(Long ownderId, String currency);

    // Check whether a wallet already exists for this user and currency.
    boolean existsByOwner_IdAndCurrency(Long ownerId, String currency);

    // Lock the wallet row for concurrent financial operations.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Wallet w WHERE w.id = :walletId")
    Optional<Wallet> findByIdForUpdate(@Param("walletId") Long walletId);
}
