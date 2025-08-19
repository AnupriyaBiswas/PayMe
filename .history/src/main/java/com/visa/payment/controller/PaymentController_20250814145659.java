package com.visa.payment.controller;

import com.visa.payment.dto.PaymentRequest;
import com.visa.payment.entity.Transaction;
import com.visa.payment.entity.User;
import com.visa.payment.service.TransactionService;
import com.visa.payment.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {
    
    private final TransactionService transactionService;
    private final UserService userService;
    
    public PaymentController(TransactionService transactionService, UserService userService) {
        this.transactionService = transactionService;
        this.userService = userService;
    }
    
    @PostMapping("/process")
    public ResponseEntity<?> processPayment(@Valid @RequestBody PaymentRequest paymentRequest, 
                                          Authentication authentication) {
        try {
            User user = userService.findByUsername(authentication.getName());
            Transaction transaction = transactionService.processPayment(
                user, paymentRequest.getAmount(), paymentRequest.getMerchantName());
            
            Map<String, Object> response = new HashMap<>();
            response.put("transactionId", transaction.getTransactionId());
            response.put("status", transaction.getStatus());
            response.put("amount", transaction.getAmount());
            response.put("merchant", transaction.getMerchantName());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/status/{transactionId}")
    public ResponseEntity<?> getTransactionStatus(@PathVariable String transactionId) {
        try {
            Transaction transaction = transactionService.findByTransactionId(transactionId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("transactionId", transaction.getTransactionId());
            response.put("status", transaction.getStatus());
            response.put("amount", transaction.getAmount());
            response.put("merchant", transaction.getMerchantName());
            response.put("createdAt", transaction.getCreatedAt());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/history/{userId}")
    public ResponseEntity<?> getTransactionHistory(@PathVariable Long userId,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "10") int size) {
        try {
            Page<Transaction> transactions = transactionService
                    .getUserTransactionHistory(userId, PageRequest.of(page, size));
            
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
