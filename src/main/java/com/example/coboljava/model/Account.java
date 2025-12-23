package com.example.coboljava.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Account {
    private String accountNumber;
    private String accountHolder;
    private BigDecimal balance;
    private String accountType; // CHECKING, SAVINGS
    private String status; // ACTIVE, INACTIVE, CLOSED
}

