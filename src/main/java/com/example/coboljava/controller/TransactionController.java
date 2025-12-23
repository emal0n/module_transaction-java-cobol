package com.example.coboljava.controller;

import com.example.coboljava.dto.TransactionRequest;
import com.example.coboljava.dto.TransactionResponse;
import com.example.coboljava.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
@Tag(name = "Transações", description = "API para processamento de transações financeiras")
public class TransactionController {
    
    @Autowired
    private TransactionService transactionService;
    
    @Operation(
        summary = "Processar transação financeira",
        description = "Processa uma transação financeira (crédito ou débito) integrando com sistema COBOL"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Transação processada com sucesso",
            content = @Content(schema = @Schema(implementation = TransactionResponse.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos ou transação falhou",
            content = @Content(schema = @Schema(implementation = TransactionResponse.class))
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor"
        )
    })
    @PostMapping
    public ResponseEntity<TransactionResponse> processTransaction(
            @Valid @RequestBody TransactionRequest request) {
        
        TransactionResponse response = transactionService.processTransaction(request);
        
        HttpStatus status = "SUCCESS".equals(response.getStatus()) 
            ? HttpStatus.OK 
            : HttpStatus.BAD_REQUEST;
        
        return ResponseEntity.status(status).body(response);
    }
    
    @Operation(
        summary = "Health check do serviço",
        description = "Verifica se o serviço de transações está operacional"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Serviço está operacional"
        )
    })
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Serviço de transações está operacional");
    }
}

