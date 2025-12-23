package com.example.coboljava.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    private String transactionId;
    private String accountNumber;
    private String transactionType; // DEBIT, CREDIT
    private BigDecimal amount;
    private String description;
    private LocalDateTime timestamp;
    private String status; // PENDING, PROCESSED, FAILED
}

