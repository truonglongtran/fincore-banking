package com.fincore.service;

import com.fincore.dto.request.LoginRequest;
import com.fincore.dto.request.RegisterRequest;
import com.fincore.dto.response.AuthResponse;
import com.fincore.entity.Account;
import com.fincore.entity.User;
import com.fincore.repository.AccountRepository;
import com.fincore.repository.UserRepository;
import com.fincore.security.CustomUserDetailsService;
import com.fincore.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new IllegalArgumentException("Username da ton tai!");
        }
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email da duoc su dung!");
        }

        User user = User.builder()
                .username(req.getUsername())
                .passwordHash(passwordEncoder.encode(req.getPassword())) // Băm BCrypt!
                .fullName(req.getFullName())
                .email(req.getEmail())
                .role("ROLE_CUSTOMER")
                .createdAt(LocalDateTime.now())
                .build();
        User savedUser = userRepository.save(user);

        // Tự động mở tặng 1 tài khoản thanh toán CHECKING kèm 1.000.000 VND trải nghiệm
        String randomAccNum = "190" + ThreadLocalRandom.current().nextInt(100000, 999999);
        Account account = Account.builder()
                .accountNumber(randomAccNum)
                .user(savedUser)
                .accountType("CHECKING")
                .balance(new BigDecimal("1000000.00"))
                .interestRate(BigDecimal.ZERO)
                .isLocked(false)
                .createdAt(LocalDateTime.now())
                .build();
        accountRepository.save(account);

        UserDetails userDetails = userDetailsService.loadUserByUsername(savedUser.getUsername());
        return AuthResponse.builder()
                .accessToken(jwtService.generateAccessToken(userDetails, savedUser.getRole()))
                .refreshToken(jwtService.generateRefreshToken(userDetails))
                .username(savedUser.getUsername())
                .role(savedUser.getRole())
                .build();
    }

    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );

        User user = userRepository.findByUsername(req.getUsername()).orElseThrow();
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());

        return AuthResponse.builder()
                .accessToken(jwtService.generateAccessToken(userDetails, user.getRole()))
                .refreshToken(jwtService.generateRefreshToken(userDetails))
                .username(user.getUsername())
                .role(user.getRole())
                .build();
    }

    public AuthResponse refreshToken(String refreshToken) {
        if (!"REFRESH".equals(jwtService.extractTokenType(refreshToken))) {
            throw new IllegalArgumentException("Token khong phai loai Refresh Token!");
        }
        String username = jwtService.extractUsername(refreshToken);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        if (!jwtService.isTokenValid(refreshToken, userDetails)) {
            throw new IllegalArgumentException("Refresh Token da het han!");
        }
        User user = userRepository.findByUsername(username).orElseThrow();
        return AuthResponse.builder()
                .accessToken(jwtService.generateAccessToken(userDetails, user.getRole()))
                .refreshToken(refreshToken)
                .username(user.getUsername())
                .role(user.getRole())
                .build();
    }
}