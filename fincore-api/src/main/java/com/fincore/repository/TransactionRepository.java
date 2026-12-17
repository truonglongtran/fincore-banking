package com.fincore.repository;

import com.fincore.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, String> {

    // Truy vấn lịch sử giao dịch (cả gửi và nhận) có lọc trạng thái tùy chọn & phân trang
    @Query("""
        SELECT t FROM Transaction t
        WHERE (t.fromAccount = :accNum OR t.toAccount = :accNum)
          AND (:status IS NULL OR t.status = :status)
        """)
    Page<Transaction> findAccountHistory(
            @Param("accNum") String accountNumber,
            @Param("status") String status,
            Pageable pageable
    );
}