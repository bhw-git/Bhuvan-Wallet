package com.payvault.wallet.auth.service.impl;

import com.payvault.wallet.auth.dto.AuthResponse;
import com.payvault.wallet.auth.dto.LoginRequest;
import com.payvault.wallet.auth.dto.RegisterRequest;
import com.payvault.wallet.auth.service.AuthService;
import com.payvault.wallet.exception.AccountDisabledException;
import com.payvault.wallet.exception.EmailAlreadyExistsException;
import com.payvault.wallet.exception.InvalidCredentialsException;
import com.payvault.wallet.security.service.JwtService;
import com.payvault.wallet.user.dto.UserResponse;
import com.payvault.wallet.user.entity.AppUser;
import com.payvault.wallet.user.enums.UserStatus;
import com.payvault.wallet.user.repository.AppUserRepository;
import lombok.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request){
        String email = normalizeEmail(request.email());

        // BCrypt accepts at most 72 UTF-8 bytes.
        if(request.password().getBytes(StandardCharsets.UTF_8).length > 72){
            throw new IllegalArgumentException("Password must not exceed 72 UTF-8 bytes");
        }
        if(userRepository.existsByEmail(email)){
            throw new EmailAlreadyExistsException();
        }
        String passwordHash = passwordEncoder.encode(request.password());
        AppUser user = new AppUser(email, passwordHash, request.displayName());

        AppUser savedUser = userRepository.save(user);
        return UserResponse.from(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request){
        String email = normalizeEmail(request.email());

        AppUser user = userRepository.findByEmail(email).orElseThrow(InvalidCredentialsException::new);
        if(!passwordEncoder.matches(request.password(), user.getPasswordHash())){
            throw new InvalidCredentialsException();
        }
        if(user.getStatus() != UserStatus.ACTIVE){
            throw new AccountDisabledException();
        }

        String token = jwtService.generateAccessToken(user);

        return new AuthResponse(token, "Bearer", jwtService.getTokenLifetimeSeconds());
    }

    private String normalizeEmail(String email){
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
