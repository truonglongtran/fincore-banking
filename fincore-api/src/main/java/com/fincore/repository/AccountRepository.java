package com.fincore.repository;

import com.fincore.entity.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, String> {

    // Giải quyết N+1 Query: lấy kèm thông tin User chỉ trong 1 câu SQL JOIN
    @Query("SELECT a FROM Account a JOIN FETCH a.user WHERE a.accountNumber = :accNum")
    Optional<Account> findByAccountNumberWithUser(@Param("accNum") String accountNumber);

    // Lấy toàn bộ tài khoản kèm chủ sở hữu mà không bị N+1 Query
    @Query("SELECT a FROM Account a JOIN FETCH a.user")
    List<Account> findAllWithUser();

    // Pessimistic Locking (tương đương SELECT ... FOR UPDATE của JDBC!)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.accountNumber = :accNum")
    Optional<Account> findByAccountNumberForUpdate(@Param("accNum") String accountNumber);
}