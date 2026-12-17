package com.fincore.service;

import com.fincore.dto.request.TransferRequest;
import com.fincore.dto.response.TransactionResponse;
import com.fincore.entity.Account;
import com.fincore.entity.Transaction;
import com.fincore.entity.User;
import com.fincore.exception.AccountLockedException;
import com.fincore.exception.InsufficientBalanceException;
import com.fincore.repository.AccountRepository;
import com.fincore.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private RedisService redisService;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TransferService transferService;

    private Account sender;
    private Account receiver;
    private TransferRequest request;

    @BeforeEach
    void setUp() {
        User userA = User.builder().username("nguyenvana").fullName("Nguyen Van A").build();
        User userB = User.builder().username("tranthib").fullName("Tran Thi B").build();

        sender = Account.builder()
                .accountNumber("190111222")
                .user(userA)
                .accountType("CHECKING")
                .balance(new BigDecimal("1000000.00"))
                .isLocked(false)
                .build();

        receiver = Account.builder()
                .accountNumber("190333444")
                .user(userB)
                .accountType("CHECKING")
                .balance(new BigDecimal("500000.00"))
                .isLocked(false)
                .build();

        request = new TransferRequest();
        request.setFromAccount("190111222");
        request.setToAccount("190333444");
        request.setAmount(new BigDecimal("200000.00"));
        request.setDescription("Test unit transfer");
    }

    @Test
    @DisplayName("1. Chuyển tiền thành công: Trừ đúng tiền + phí 1,100 VND, xóa cache & gửi biên lai async")
    void transfer_Success() {
        // Arrange
        when(transactionRepository.findById("IDEM-001")).thenReturn(Optional.empty());
        when(accountRepository.findByAccountNumberForUpdate("190111222")).thenReturn(Optional.of(sender));
        when(accountRepository.findByAccountNumberForUpdate("190333444")).thenReturn(Optional.of(receiver));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        TransactionResponse receipt = transferService.transfer(request, "IDEM-001");

        // Assert
        assertEquals("IDEM-001", receipt.getTransactionId());
        assertEquals(new BigDecimal("798900.00"), sender.getBalance());   // 1,000,000 - 200,000 - 1,100
        assertEquals(new BigDecimal("700000.00"), receiver.getBalance()); // 500,000 + 200,000

        // Kiểm chứng hành vi phụ (side effects)
        verify(redisService).evictCache("account:190111222");
        verify(redisService).evictCache("account:190333444");
        verify(notificationService).sendTransferReceipt(any(TransactionResponse.class));
    }

    @Test
    @DisplayName("2. Idempotency: Gửi trùng mã giao dịch -> Trả về biên lai cũ, KHÔNG trừ tiền lần 2")
    void transfer_IdempotencyKeyExists_ShouldNotDeductAgain() {
        // Arrange
        Transaction existingTx = Transaction.builder()
                .transactionId("IDEM-DUP")
                .fromAccount("190111222")
                .toAccount("190333444")
                .amount(new BigDecimal("200000.00"))
                .status("SUCCESS")
                .build();
        when(transactionRepository.findById("IDEM-DUP")).thenReturn(Optional.of(existingTx));

        // Act
        TransactionResponse response = transferService.transfer(request, "IDEM-DUP");

        // Assert
        assertEquals("IDEM-DUP", response.getTransactionId());
        verify(accountRepository, never()).findByAccountNumberForUpdate(any());
        verify(transactionRepository, never()).save(any());
        verify(notificationService, never()).sendTransferReceipt(any());
    }

    @Test
    @DisplayName("3. Thất bại: Không đủ số dư -> Ném InsufficientBalanceException")
    void transfer_InsufficientBalance_ShouldThrow() {
        // Arrange
        request.setAmount(new BigDecimal("2000000.00"));
        when(transactionRepository.findById(any())).thenReturn(Optional.empty());
        when(accountRepository.findByAccountNumberForUpdate("190111222")).thenReturn(Optional.of(sender));
        when(accountRepository.findByAccountNumberForUpdate("190333444")).thenReturn(Optional.of(receiver));

        // Act & Assert
        assertThrows(InsufficientBalanceException.class, () -> transferService.transfer(request, "IDEM-FAIL"));
        verify(transactionRepository, never()).save(any());
    }

    @Test
    @DisplayName("4. Thất bại: Tài khoản nguồn bị khóa -> Ném AccountLockedException")
    void transfer_AccountLocked_ShouldThrow() {
        // Arrange
        sender.setLocked(true);
        when(transactionRepository.findById(any())).thenReturn(Optional.empty());
        when(accountRepository.findByAccountNumberForUpdate("190111222")).thenReturn(Optional.of(sender));
        when(accountRepository.findByAccountNumberForUpdate("190333444")).thenReturn(Optional.of(receiver));

        // Act & Assert
        assertThrows(AccountLockedException.class, () -> transferService.transfer(request, "IDEM-LOCK"));
        verify(transactionRepository, never()).save(any());
    }
}