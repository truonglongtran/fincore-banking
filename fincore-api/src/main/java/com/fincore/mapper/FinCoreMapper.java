package com.fincore.mapper;

import com.fincore.dto.response.AccountResponse;
import com.fincore.dto.response.TransactionResponse;
import com.fincore.entity.Account;
import com.fincore.entity.Transaction;

public class FinCoreMapper {

    private FinCoreMapper() {}

    public static AccountResponse toAccountResponse(Account account) {
        return AccountResponse.builder()
                .accountNumber(account.getAccountNumber())
                .ownerName(account.getUser().getFullName()) // Dữ liệu đã được nạp sẵn qua JOIN FETCH
                .accountType(account.getAccountType())
                .balance(account.getBalance())
                .locked(account.isLocked())
                .build();
    }

    public static TransactionResponse toTransactionResponse(Transaction tx) {
        return TransactionResponse.builder()
                .transactionId(tx.getTransactionId())
                .fromAccount(tx.getFromAccount())
                .toAccount(tx.getToAccount())
                .amount(tx.getAmount())
                .fee(tx.getFee())
                .type(tx.getType())
                .status(tx.getStatus())
                .description(tx.getDescription())
                .createdAt(tx.getCreatedAt())
                .build();
    }
}