package com.delivery.auth.service;

import com.delivery.auth.dto.AuthDTO;
import com.delivery.auth.model.Account;
import com.delivery.auth.repository.AccountRepository;
import com.delivery.auth.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthDTO.AuthResponse register(AuthDTO.RegisterRequest request) {
        if (accountRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already in use: " + request.getEmail());
        }

        Account.Role role = request.getRole() != null ? request.getRole() : Account.Role.CUSTOMER;

        Account account = Account.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .build();

        accountRepository.save(account);
        log.info("Registered new account: {} ({})", account.getEmail(), account.getRole());

        return buildResponse(account);
    }

    public AuthDTO.AuthResponse login(AuthDTO.LoginRequest request) {
        Account account = accountRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), account.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        log.info("Account logged in: {}", account.getEmail());
        return buildResponse(account);
    }

    private AuthDTO.AuthResponse buildResponse(Account account) {
        String token = jwtUtil.generateToken(account.getEmail(), account.getRole().name());
        return AuthDTO.AuthResponse.builder()
                .token(token)
                .email(account.getEmail())
                .role(account.getRole())
                .build();
    }
}
