package com.example.coboljava.service;

import com.example.coboljava.dto.TransactionRequest;
import com.example.coboljava.dto.TransactionResponse;
import com.example.coboljava.model.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class TransactionService {
    
    private static final Logger logger = LoggerFactory.getLogger(TransactionService.class);
    
    @Autowired
    private CobolIntegrationService cobolIntegrationService;
    
    /**
     * Processa uma transação financeira
     */
    public TransactionResponse processTransaction(TransactionRequest request) {
        try {
            // Valida tipo de transação
            if (!"DEBIT".equalsIgnoreCase(request.getTransactionType()) && 
                !"CREDIT".equalsIgnoreCase(request.getTransactionType())) {
                return createErrorResponse(
                    null,
                    "Tipo de transação inválido. Use DEBIT ou CREDIT",
                    request
                );
            }
            
            // Cria objeto Transaction
            Transaction transaction = new Transaction();
            transaction.setTransactionId(UUID.randomUUID().toString());
            transaction.setAccountNumber(request.getAccountNumber());
            transaction.setTransactionType(request.getTransactionType().toUpperCase());
            transaction.setAmount(request.getAmount());
            transaction.setDescription(request.getDescription());
            transaction.setTimestamp(LocalDateTime.now());
            transaction.setStatus("PENDING");
            
            logger.info("Processando transação: {}", transaction.getTransactionId());
            
            // Processa via COBOL
            CobolIntegrationService.TransactionResult result = 
                cobolIntegrationService.processTransaction(transaction);
            
            // Cria resposta
            TransactionResponse response = new TransactionResponse();
            response.setTransactionId(result.getTransactionId());
            response.setAccountNumber(transaction.getAccountNumber());
            response.setTransactionType(transaction.getTransactionType());
            response.setAmount(result.getAmount());
            response.setNewBalance(result.getNewBalance());
            response.setStatus(result.getStatus());
            response.setMessage(result.getMessage());
            response.setTimestamp(LocalDateTime.now());
            
            logger.info("Transação processada: {} - Status: {}", 
                result.getTransactionId(), result.getStatus());
            
            return response;
            
        } catch (Exception e) {
            logger.error("Erro ao processar transação: {}", e.getMessage(), e);
            return createErrorResponse(
                UUID.randomUUID().toString(),
                "Erro interno ao processar transação: " + e.getMessage(),
                request
            );
        }
    }
    
    private TransactionResponse createErrorResponse(
            String transactionId, String message, TransactionRequest request) {
        TransactionResponse response = new TransactionResponse();
        response.setTransactionId(transactionId);
        response.setAccountNumber(request != null ? request.getAccountNumber() : null);
        response.setTransactionType(request != null ? request.getTransactionType() : null);
        response.setAmount(request != null ? request.getAmount() : BigDecimal.ZERO);
        response.setNewBalance(BigDecimal.ZERO);
        response.setStatus("FAILED");
        response.setMessage(message);
        response.setTimestamp(LocalDateTime.now());
        return response;
    }
}

