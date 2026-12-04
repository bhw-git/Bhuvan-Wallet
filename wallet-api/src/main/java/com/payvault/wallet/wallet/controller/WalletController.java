package com.payvault.wallet.wallet.controller;

import com.payvault.wallet.auth.dto.CreateWalletRequest;
import com.payvault.wallet.auth.dto.WalletResponse;
import com.payvault.wallet.wallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {
    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping
    public ResponseEntity<WalletResponse> createWallet(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateWalletRequest request) {

        Long ownerId = getOwnerId(jwt);

        WalletResponse response =
                walletService.createWallet(ownerId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<WalletResponse>> getMyWallets(
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(
                walletService.getMyWallets(getOwnerId(jwt))
        );
    }

    @GetMapping("/{walletId}")
    public ResponseEntity<WalletResponse> getMyWallet(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long walletId) {

        return ResponseEntity.ok(
                walletService.getMyWallet(getOwnerId(jwt), walletId)
        );
    }

    private Long getOwnerId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
