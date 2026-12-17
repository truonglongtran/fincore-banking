package com.fincore.controller;

import com.fincore.dto.response.ApiResponse;
import com.fincore.exception.AccountLockedException;
import com.fincore.exception.AccountNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/demo-accounts")
public class AccountDemoController {

    // 1. @PathVariable: Lấy biến nằm trực tiếp trong đường dẫn URL
    // VD: GET /api/v1/demo-accounts/190111222
    @GetMapping("/{accountNumber}")
    public ApiResponse<Map<String, Object>> getAccountDetail(@PathVariable String accountNumber) {
        if ("999999999".equals(accountNumber)) {
            throw new AccountNotFoundException("Khong tim thay so tai khoan: " + accountNumber);
        }
        if ("000000000".equals(accountNumber)) {
            throw new AccountLockedException("Tai khoan " + accountNumber + " dang bi tam khoa!");
        }

        Map<String, Object> mockData = Map.of(
                "accountNumber", accountNumber,
                "ownerName", "Nguyen Van A",
                "balance", new BigDecimal("5000000.00")
        );
        return ApiResponse.ok("Truy van thong tin tai khoan thanh cong", mockData);
    }

    // 2. @RequestParam: Lấy tham số truy vấn sau dấu '?' (phân trang, lọc)
    // VD: GET /api/v1/demo-accounts/190111222/transactions?page=0&size=5&status=SUCCESS
    @GetMapping("/{accountNumber}/transactions")
    public ApiResponse<Map<String, Object>> getTransactions(
            @PathVariable String accountNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {

        Map<String, Object> filterInfo = Map.of(
                "accountNumber", accountNumber,
                "page", page,
                "size", size,
                "statusFilter", status != null ? status : "ALL"
        );
        return ApiResponse.ok("Lay danh sach giao dich thanh cong", filterInfo);
    }
}