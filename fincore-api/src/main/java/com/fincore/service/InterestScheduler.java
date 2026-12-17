package com.fincore.service;

import com.fincore.entity.Account;
import com.fincore.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InterestScheduler {

    private final AccountRepository accountRepository;
    private final RedisService redisService;

    // Demo: Chạy mỗi 60 giây để bạn dễ quan sát trên Terminal.
    // Thực tế cuối tháng (00:00 ngày 1 hàng tháng) sẽ dùng: @Scheduled(cron = "0 0 0 1 * ?")
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void calculateSavingsInterest() {
        List<Account> savingsAccounts = accountRepository.findAll().stream()
                .filter(acc -> "SAVINGS".equalsIgnoreCase(acc.getAccountType()) && !acc.isLocked())
                .toList();

        if (savingsAccounts.isEmpty()) {
            log.info("[Scheduler] Khong co tai khoan SAVINGS nao de tinh lai.");
            return;
        }

        for (Account acc : savingsAccounts) {
            BigDecimal rate = acc.getInterestRate();
            if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            // Tính lãi tháng: balance * (interestRate / 12)
            BigDecimal monthlyInterest = acc.getBalance()
                    .multiply(rate)
                    .divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);

            acc.setBalance(acc.getBalance().add(monthlyInterest));
            redisService.evictCache("account:" + acc.getAccountNumber());

            log.info("[Scheduler] Da cong lai +{} VND cho tai khoan tiet kiem {} (so du moi: {})",
                    monthlyInterest, acc.getAccountNumber(), acc.getBalance());
        }
    }
}