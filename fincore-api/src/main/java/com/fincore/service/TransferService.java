package com.fincore.service;

import com.fincore.dto.request.TransferRequest;
import com.fincore.dto.response.TransactionResponse;
import com.fincore.entity.Account;
import com.fincore.entity.Transaction;
import com.fincore.exception.AccountLockedException;
import com.fincore.exception.AccountNotFoundException;
import com.fincore.exception.InsufficientBalanceException;
import com.fincore.mapper.FinCoreMapper;
import com.fincore.repository.AccountRepository;
import com.fincore.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferService {

    private static final BigDecimal CHECKING_FEE = new BigDecimal("1100.00");

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final RedisService redisService;
    private final NotificationService notificationService;

    @Transactional(rollbackFor = Exception.class)
    public TransactionResponse transfer(TransferRequest request, String idempotencyKey) {
        String fromAccNum = request.getFromAccount();
        String toAccNum = request.getToAccount();
        BigDecimal amount = request.getAmount();
        

        if (fromAccNum.equals(toAccNum)) {
            throw new IllegalArgumentException("Khong the chuyen tien cho chinh minh!");
        }

        // 1. KIỂM TRA IDEMPOTENCY KEY: Nếu mã giao dịch đã tồn tại -> trả về biên lai cũ, KHÔNG trừ tiền lần 2!
        String txId = (idempotencyKey != null && !idempotencyKey.isBlank())
                ? idempotencyKey.trim()
                : "TX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Optional<Transaction> existingTx = transactionRepository.findById(txId);
        if (existingTx.isPresent()) {
            return FinCoreMapper.toTransactionResponse(existingTx.get());
        }

        // 2. KHÓA BI QUAN (PESSIMISTIC_WRITE) THEO THỨ TỰ ALPHABET ĐỂ CHỐNG DEADLOCK
        String firstLock = fromAccNum.compareTo(toAccNum) < 0 ? fromAccNum : toAccNum;
        String secondLock = fromAccNum.compareTo(toAccNum) < 0 ? toAccNum : fromAccNum;

        Account firstAcc = accountRepository.findByAccountNumberForUpdate(firstLock)
                .orElseThrow(() -> new AccountNotFoundException("Tai khoan khong ton tai: " + firstLock));
        Account secondAcc = accountRepository.findByAccountNumberForUpdate(secondLock)
                .orElseThrow(() -> new AccountNotFoundException("Tai khoan khong ton tai: " + secondLock));

        Account sender = fromAccNum.equals(firstLock) ? firstAcc : secondAcc;
        Account receiver = toAccNum.equals(firstLock) ? firstAcc : secondAcc;

        // 3. KIỂM TRA TRẠNG THÁI KHÓA & SỐ DƯ
        if (sender.isLocked()) {
            throw new AccountLockedException("Tai khoan nguon dang bi khoa: " + fromAccNum);
        }
        if (receiver.isLocked()) {
            throw new AccountLockedException("Tai khoan dich dang bi khoa: " + toAccNum);
        }

        BigDecimal fee = "CHECKING".equalsIgnoreCase(sender.getAccountType()) ? CHECKING_FEE : BigDecimal.ZERO;
        BigDecimal totalDeduction = amount.add(fee);

        if (sender.getBalance().compareTo(totalDeduction) < 0) {
            throw new InsufficientBalanceException(
                    "So du khong du! Can toi thieu " + totalDeduction + " VND (da gom phi " + fee + " VND)");
        }

        // 4. CẬP NHẬT SỐ DƯ (Hibernate Dirty Checking tự động đồng bộ xuống DB khi commit)
        sender.setBalance(sender.getBalance().subtract(totalDeduction));
        receiver.setBalance(receiver.getBalance().add(amount));

        // 5. GHI SỔ CÁI GIAO DỊCH
        Transaction transaction = Transaction.builder()
                .transactionId(txId)
                .fromAccount(fromAccNum)
                .toAccount(toAccNum)
                .amount(amount)
                .fee(fee)
                .type("TRANSFER")
                .status("SUCCESS")
                .description(request.getDescription() != null ? request.getDescription() : "Chuyen khoan noi bo FinCore")
                .build();

        Transaction savedTx = transactionRepository.save(transaction);
        redisService.evictCache("account:" + fromAccNum);
        redisService.evictCache("account:" + toAccNum);
        notificationService.sendTransferReceipt(FinCoreMapper.toTransactionResponse(savedTx));
        return FinCoreMapper.toTransactionResponse(savedTx);
    }
}