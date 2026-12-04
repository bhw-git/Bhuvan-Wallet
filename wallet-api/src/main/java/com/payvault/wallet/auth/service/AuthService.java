package com.payvault.wallet.auth.service;

import com.payvault.wallet.auth.dto.AuthResponse;
import com.payvault.wallet.auth.dto.LoginRequest;
import com.payvault.wallet.auth.dto.RegisterRequest;
import com.payvault.wallet.user.dto.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
