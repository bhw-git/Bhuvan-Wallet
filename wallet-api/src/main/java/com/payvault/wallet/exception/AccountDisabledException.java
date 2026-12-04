package com.payvault.wallet.exception;

public class AccountDisabledException extends RuntimeException {
    public AccountDisabledException(){
        super("This account is currently suspended");
    }
}
