package com.fincore.controller;

import com.fincore.dto.response.ApiResponse;
import com.fincore.entity.Account;
import com.fincore.exception.AccountNotFoundException;
import com.fincore.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/accounts")
@RequiredArgsConstructor
public class AdminAccountController {

    private final AccountRepository accountRepository;

    @PutMapping("/{accountNumber}/lock")
    @Transactional
    public ApiResponse<String> toggleLock(
            @PathVariable String accountNumber,
            @RequestParam boolean locked) {
        Account account = accountRepository.findById(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Khong tim thay tai khoan: " + accountNumber));
        account.setLocked(locked);
        return ApiResponse.ok(
                locked ? "Da KHOA tai khoan " + accountNumber : "Da MO KHOA tai khoan " + accountNumber,
                null
        );
    }
}