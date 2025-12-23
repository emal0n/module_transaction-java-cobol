package com.example.coboljava.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Resposta do processamento de transação financeira")
public class TransactionResponse {
    
    @Schema(description = "ID único da transação", example = "550e8400-e29b-41d4-a716-446655440000")
    private String transactionId;
    
    @Schema(description = "Número da conta bancária", example = "12345678901234567890")
    private String accountNumber;
    
    @Schema(description = "Tipo de transação processada", example = "CREDIT")
    private String transactionType;
    
    @Schema(description = "Valor da transação", example = "100.50")
    private BigDecimal amount;
    
    @Schema(description = "Novo saldo da conta após a transação", example = "1100.50")
    private BigDecimal newBalance;
    
    @Schema(description = "Status do processamento", example = "SUCCESS", 
            allowableValues = {"SUCCESS", "FAILED"})
    private String status;
    
    @Schema(description = "Mensagem descritiva do resultado", example = "Transação processada com sucesso")
    private String message;
    
    @Schema(description = "Data e hora do processamento", example = "2024-01-01T12:00:00")
    private LocalDateTime timestamp;
}

