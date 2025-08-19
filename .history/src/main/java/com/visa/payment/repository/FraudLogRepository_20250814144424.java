package com.visa.payment.repository;

import com.visa.payment.entity.FraudLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FraudLogRepository extends JpaRepository<FraudLog, Long> {
    List<FraudLog> findByTransactionId(Long transactionId);
    List<FraudLog> findByIsFlaggedTrue();
}
