package com.fincore.controller;

import com.fincore.dto.response.AccountResponse;
import com.fincore.dto.response.ApiResponse;
import com.fincore.dto.response.TransactionResponse;
import com.fincore.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @GetMapping
    public ApiResponse<List<AccountResponse>> getAllAccounts() {
        return ApiResponse.ok("Lay danh sach tai khoan thanh cong", accountService.getAllAccounts());
    }

    @GetMapping("/{accountNumber}")
    public ApiResponse<AccountResponse> getAccountDetail(@PathVariable String accountNumber) {
        return ApiResponse.ok("Lay thong tin tai khoan thanh cong", accountService.getAccountByNumber(accountNumber));
    }

    @GetMapping("/{accountNumber}/transactions")
    public ApiResponse<Page<TransactionResponse>> getHistory(
            @PathVariable String accountNumber,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return ApiResponse.ok(
                "Lay lich su giao dich thanh cong",
                accountService.getTransactionHistory(accountNumber, status, page, size)
        );
    }
}