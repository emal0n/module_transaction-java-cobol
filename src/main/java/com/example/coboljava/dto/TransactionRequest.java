package com.example.coboljava.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Requisição para processamento de transação financeira")
public class TransactionRequest {
    
    @NotBlank(message = "Número da conta é obrigatório")
    @Schema(description = "Número da conta bancária", example = "12345678901234567890", required = true)
    private String accountNumber;
    
    @NotBlank(message = "Tipo de transação é obrigatório")
    @Schema(description = "Tipo de transação: CREDIT ou DEBIT", example = "CREDIT", required = true, 
            allowableValues = {"CREDIT", "DEBIT"})
    private String transactionType;
    
    @NotNull(message = "Valor é obrigatório")
    @DecimalMin(value = "0.01", message = "Valor deve ser maior que zero")
    @Schema(description = "Valor da transação", example = "100.50", required = true, minimum = "0.01")
    private BigDecimal amount;
    
    @Schema(description = "Descrição da transação", example = "Depósito em conta")
    private String description;
}

