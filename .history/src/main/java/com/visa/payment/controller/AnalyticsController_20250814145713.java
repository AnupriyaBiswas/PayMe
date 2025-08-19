package com.visa.payment.controller;

import com.visa.payment.entity.TransactionStatus;
import com.visa.payment.repository.TransactionRepository;
import com.visa.payment.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {
    
    private final TransactionService transactionService;
    private final TransactionRepository transactionRepository;
    
    public AnalyticsController(TransactionService transactionService,
                             TransactionRepository transactionRepository) {
        this.transactionService = transactionService;
        this.transactionRepository = transactionRepository;
    }
    
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboardMetrics() {
        try {
            Map<String, Object> metrics = new HashMap<>();
            
            // Today's transaction counts
            long completedToday = transactionService.getTodayTransactionCount(TransactionStatus.COMPLETED);
            long failedToday = transactionService.getTodayTransactionCount(TransactionStatus.FAILED);
            long pendingToday = transactionService.getTodayTransactionCount(TransactionStatus.PENDING);
            
            metrics.put("todayCompleted", completedToday);
            metrics.put("todayFailed", failedToday);
            metrics.put("todayPending", pendingToday);
            metrics.put("todayTotal", completedToday + failedToday + pendingToday);
            
            // Success rate
            long total = completedToday + failedToday;
            double successRate = total > 0 ? (double) completedToday / total * 100 : 0;
            metrics.put("successRate", Math.round(successRate * 100.0) / 100.0);
            
            // Top merchants
            List<Object[]> topMerchants = transactionRepository.findTopMerchants();
            metrics.put("topMerchants", topMerchants);
            
            return ResponseEntity.ok(metrics);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
