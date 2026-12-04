package com.payvault.wallet.exception;

public class WalletAlreadyExistsException extends RuntimeException {
    public WalletAlreadyExistsException(){
        super("A wallet already exists for this currency");
    }
}
