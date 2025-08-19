package com.visa.payment.service;

import com.visa.payment.entity.Transaction;
import com.visa.payment.entity.TransactionStatus;
import com.visa.payment.entity.User;
import com.visa.payment.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final FraudDetectionService fraudDetectionService;
    
    public TransactionService(TransactionRepository transactionRepository, 
                            FraudDetectionService fraudDetectionService) {
        this.transactionRepository = transactionRepository;
        this.fraudDetectionService = fraudDetectionService;
    }
    
    @Transactional
    public Transaction processPayment(User user, BigDecimal amount, String merchantName) {
        Transaction transaction = new Transaction();
        transaction.setTransactionId("TXN-" + UUID.randomUUID().toString());
        transaction.setUser(user);
        transaction.setAmount(amount);
        transaction.setMerchantName(merchantName);
        
        transaction = transactionRepository.save(transaction);
        fraudDetectionService.assessTransaction(transaction);
        simulatePaymentProcessing(transaction);
        
        return transactionRepository.save(transaction);
    }
    
    private void simulatePaymentProcessing(Transaction transaction) {
        if (Math.random() > 0.1) {
            transaction.setStatus(TransactionStatus.COMPLETED);
        } else {
            transaction.setStatus(TransactionStatus.FAILED);
        }
    }
    
    public Transaction findByTransactionId(String transactionId) {
        return transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + transactionId));
    }
    
    public Page<Transaction> getUserTransactionHistory(Long userId, Pageable pageable) {
        return transactionRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }
    
    public long getTodayTransactionCount(TransactionStatus status) {
        return transactionRepository.countByStatusAndDate(status, LocalDateTime.now());
    }
}
