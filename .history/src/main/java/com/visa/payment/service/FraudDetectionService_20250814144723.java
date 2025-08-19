package com.visa.payment.service;

import com.visa.payment.entity.FraudLog;
import com.visa.payment.entity.Transaction;
import com.visa.payment.repository.FraudLogRepository;
import com.visa.payment.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class FraudDetectionService {
    
    private final FraudLogRepository fraudLogRepository;
    private final TransactionRepository transactionRepository;
    
    public FraudDetectionService(FraudLogRepository fraudLogRepository, 
                               TransactionRepository transactionRepository) {
        this.fraudLogRepository = fraudLogRepository;
        this.transactionRepository = transactionRepository;
    }
    
    public void assessTransaction(Transaction transaction) {
        int riskScore = calculateRiskScore(transaction);
        
        FraudLog fraudLog = new FraudLog();
        fraudLog.setTransaction(transaction);
        fraudLog.setRiskScore(riskScore);
        fraudLog.setIsFlagged(riskScore > 70);
        fraudLog.setReason(generateRiskReason(transaction, riskScore));
        
        fraudLogRepository.save(fraudLog);
    }
    
    private int calculateRiskScore(Transaction transaction) {
        int score = 0;
        
        if (transaction.getAmount().compareTo(new BigDecimal("1000")) > 0) {
            score += 30;
        }
        
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        long recentTransactions = transactionRepository
                .countUserTransactionsSince(transaction.getUser().getId(), oneHourAgo);
        
        if (recentTransactions > 5) {
            score += 40;
        } else if (recentTransactions > 3) {
            score += 20;
        }
        
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        BigDecimal dailyAmount = transactionRepository
                .sumUserTransactionAmountSince(transaction.getUser().getId(), startOfDay);
        
        if (dailyAmount != null && dailyAmount.compareTo(new BigDecimal("5000")) > 0) {
            score += 25;
        }
        
        return Math.min(score, 100);
    }
    
    private String generateRiskReason(Transaction transaction, int riskScore) {
        if (riskScore > 70) {
            return "High risk: Large amount + frequent transactions";
        } else if (riskScore > 50) {
            return "Medium risk: Suspicious transaction pattern";
        } else {
            return "Low risk: Normal transaction";
        }
    }
}
