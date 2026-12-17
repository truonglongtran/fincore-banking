package com.fincore.service;

import com.fincore.dto.response.AccountResponse;
import com.fincore.dto.response.TransactionResponse;
import com.fincore.exception.AccountNotFoundException;
import com.fincore.mapper.FinCoreMapper;
import com.fincore.repository.AccountRepository;
import com.fincore.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;
import java.time.Duration;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true) // Tối ưu hiệu năng cho các tác vụ chỉ đọc (không cần dirty-checking)
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final RedisService redisService;

    // Trong AccountService.java: tiêm thêm private final RedisService redisService;
    public AccountResponse getAccountByNumber(String accountNumber) {
        String cacheKey = "account:" + accountNumber;

        // 1. Tìm trong Redis RAM trước (tốc độ < 1ms)
        Optional<AccountResponse> cached = redisService.getCache(cacheKey, AccountResponse.class);
        if (cached.isPresent()) {
            return cached.get();
        }

        // 2. Cache Miss -> Đọc từ PostgreSQL và nạp lại vào Redis trong 60 giây
        AccountResponse response = accountRepository.findByAccountNumberWithUser(accountNumber)
                .map(FinCoreMapper::toAccountResponse)
                .orElseThrow(() -> new AccountNotFoundException("Khong tim thay tai khoan: " + accountNumber));

        redisService.setCache(cacheKey, response, Duration.ofSeconds(60));
        return response;
    }

    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAllWithUser().stream()
                .map(FinCoreMapper::toAccountResponse)
                .toList();
    }

    public Page<TransactionResponse> getTransactionHistory(String accountNumber, String status, int page, int size) {
        if (!accountRepository.existsById(accountNumber)) {
            throw new AccountNotFoundException("Khong tim thay tai khoan: " + accountNumber);
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return transactionRepository.findAccountHistory(accountNumber, status, pageable)
                .map(FinCoreMapper::toTransactionResponse);
    }
}