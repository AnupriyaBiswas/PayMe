package com.visa.payment.repository;

import com.visa.payment.entity.Transaction;
import com.visa.payment.entity.TransactionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByTransactionId(String transactionId);
    Page<Transaction> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.user.id = :userId AND t.createdAt >= :since")
    long countUserTransactionsSince(@Param("userId") Long userId, @Param("since") LocalDateTime since);
    
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user.id = :userId AND t.createdAt >= :since")
    BigDecimal sumUserTransactionAmountSince(@Param("userId") Long userId, @Param("since") LocalDateTime since);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.status = :status AND DATE(t.createdAt) = DATE(:date)")
    long countByStatusAndDate(@Param("status") TransactionStatus status, @Param("date") LocalDateTime date);
    
    @Query("SELECT t.merchantName, COUNT(t) as count FROM Transaction t WHERE t.status = 'COMPLETED' GROUP BY t.merchantName ORDER BY count DESC")
    List<Object[]> findTopMerchants();
}
