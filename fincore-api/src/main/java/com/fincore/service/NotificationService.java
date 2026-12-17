package com.fincore.service;

import com.fincore.dto.response.TransactionResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class NotificationService {

    @Async("notificationExecutor")
    public void sendTransferReceipt(TransactionResponse receipt) {
        String currentThread = Thread.currentThread().getName();
        log.info("[{}] Bat dau gui bien lai giao dich {} (so tien: {} VND)...",
                currentThread, receipt.getTransactionId(), receipt.getAmount());
        try {
            // Giả lập độ trễ 3 giây khi gọi SMTP Email / SMS Gateway bên thứ 3
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.info("[{}] DA GUI XONG bien lai cho {} -> {}",
                currentThread, receipt.getFromAccount(), receipt.getToAccount());
    }
}