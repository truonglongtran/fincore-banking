package com.fincore.controller;

import com.fincore.dto.request.TransferRequest;
import com.fincore.dto.response.ApiResponse;
import com.fincore.dto.response.TransactionResponse;
import com.fincore.service.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.Duration;
import com.fincore.service.RedisService;
import com.fincore.exception.RateLimitExceededException;


@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;
    private final RedisService redisService;

    @PostMapping
    public ResponseEntity<ApiResponse<TransactionResponse>> createTransfer(
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody TransferRequest request) {
        String rateKey = "rate:transfer:" + request.getFromAccount();
        if (redisService.isRateLimited(rateKey, 5, Duration.ofSeconds(60))) {
            throw new RateLimitExceededException("Ban thao tac qua nhanh! Vui long thu lai sau 1 phut.");
        }
        TransactionResponse receipt = transferService.transfer(request, idempotencyKey);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Giao dich chuyen khoan thanh cong", receipt));
    }
}