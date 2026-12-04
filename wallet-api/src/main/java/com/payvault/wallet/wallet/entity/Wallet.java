package com.payvault.wallet.wallet.entity;

import com.payvault.wallet.user.entity.AppUser;
import com.payvault.wallet.wallet.enums.WalletStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;

@Data
@Entity
@Table(name="wallets",
        uniqueConstraints={@UniqueConstraint(name="uk_wallet_user_currency", columnNames={"user_id", "currency"})},
        indexes = {@Index(name = "idx_wallet_user_id", columnList="user_id")})

@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser owner;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WalletStatus status;

    // Used by Hibernate for optimistic locking.
    @Version
    @Column(nullable = false)
    private long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Wallet(AppUser owner, String currency) {
        this.owner = Objects.requireNonNull(
                owner, "Wallet owner is required"
        );

        if (currency == null ||
                !currency.trim().matches("[A-Za-z]{3}")) {
            throw new IllegalArgumentException(
                    "Currency must be a three-letter code"
            );
        }

        this.currency = currency.trim().toUpperCase(Locale.ROOT);
        this.balance = new BigDecimal("0.00");
        this.status = WalletStatus.ACTIVE;
    }

    public void credit(BigDecimal amount) {
        validateAmount(amount);
        validateActive();

        this.balance = this.balance.add(amount);
    }

    public void debit(BigDecimal amount) {
        validateAmount(amount);
        validateActive();

        if (this.balance.compareTo(amount) < 0) {
            throw new IllegalStateException(
                    "Insufficient wallet balance"
            );
        }

        this.balance = this.balance.subtract(amount);
    }

    public void freeze() {
        if (this.status == WalletStatus.CLOSED) {
            throw new IllegalStateException(
                    "A closed wallet cannot be frozen"
            );
        }

        this.status = WalletStatus.FROZEN;
    }

    public void unfreeze() {
        if (this.status != WalletStatus.FROZEN) {
            throw new IllegalStateException(
                    "Only a frozen wallet can be unfrozen"
            );
        }

        this.status = WalletStatus.ACTIVE;
    }

    public void close() {
        if (this.balance.signum() != 0) {
            throw new IllegalStateException(
                    "Wallet balance must be zero before closing"
            );
        }

        this.status = WalletStatus.CLOSED;
    }

    private void validateActive() {
        if (this.status != WalletStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Wallet is not active"
            );
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero"
            );
        }

        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Amount cannot have more than two decimal places"
            );
        }
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
