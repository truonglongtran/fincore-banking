package com.fincore.controller;

import com.fincore.dto.request.LoginRequest;
import com.fincore.dto.request.RegisterRequest;
import com.fincore.dto.response.ApiResponse;
import com.fincore.dto.response.AuthResponse;
import com.fincore.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.fincore.security.JwtService;
import com.fincore.service.RedisService;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RedisService redisService;
    private final JwtService jwtService;

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok("Dang ky tai khoan thanh cong", authService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok("Dang nhap thanh cong", authService.login(request));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            redisService.blacklistToken(token, jwtService.getRemainingExpirationMs(token));
        }
        return ApiResponse.ok("Dang xuat thanh cong, Token da bi vo hieu hoa!", null);
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthResponse> refresh(@RequestBody Map<String, String> body) {
        return ApiResponse.ok("Cap lai Access Token thanh cong", authService.refreshToken(body.get("refreshToken")));
    }
}