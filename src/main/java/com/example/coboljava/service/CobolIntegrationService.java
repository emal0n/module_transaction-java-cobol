package com.example.coboljava.service;

import com.example.coboljava.model.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class CobolIntegrationService {
    
    private static final Logger logger = LoggerFactory.getLogger(CobolIntegrationService.class);
    
    @Value("${cobol.program.path:./cobol/bin/transaction_processor}")
    private String cobolProgramPath;
    
    @Value("${cobol.data.directory:./cobol/data}")
    private String cobolDataDirectory;
    
    private static final DateTimeFormatter COBOL_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    
    /**
     * Processa uma transação através do programa COBOL
     * 
     * @param transaction Transação a ser processada
     * @return Resultado do processamento
     */
    public TransactionResult processTransaction(Transaction transaction) {
        try {
            // Cria diretório de dados se não existir
            Path dataDir = Paths.get(cobolDataDirectory);
            if (!Files.exists(dataDir)) {
                Files.createDirectories(dataDir);
            }
            
            // Gera arquivo de entrada para o COBOL
            String inputFile = createCobolInputFile(transaction);
            
            // Executa programa COBOL
            ProcessResult result = executeCobolProgram(inputFile);
            
            // Lê resultado do arquivo de saída
            TransactionResult transactionResult = readCobolOutputFile(transaction.getTransactionId());
            
            // Limpa arquivos temporários
            cleanupTempFiles(transaction.getTransactionId());
            
            return transactionResult;
            
        } catch (NumberFormatException e) {
            logger.error("Erro ao processar número no arquivo COBOL: {}", e.getMessage(), e);
            return new TransactionResult(
                transaction.getTransactionId(),
                "FAILED",
                transaction.getAmount(),
                transaction.getAmount(),
                "Erro no formato numérico: " + e.getMessage()
            );
        } catch (Exception e) {
            logger.error("Erro ao processar transação via COBOL: {}", e.getMessage(), e);
            return new TransactionResult(
                transaction.getTransactionId(),
                "FAILED",
                transaction.getAmount(),
                transaction.getAmount(),
                "Erro no processamento: " + e.getMessage()
            );
        }
    }
    
    /**
     * Cria arquivo de entrada no formato esperado pelo COBOL
     */
    private String createCobolInputFile(Transaction transaction) throws IOException {
        String fileName = cobolDataDirectory + "/input_" + transaction.getTransactionId() + ".dat";
        Path filePath = Paths.get(fileName);
        
        // Formato: ACCOUNT_NUMBER|TRANSACTION_TYPE|AMOUNT|DESCRIPTION|TIMESTAMP
        String line = String.format("%-20s|%-10s|%015.2f|%-50s|%s",
            transaction.getAccountNumber(),
            transaction.getTransactionType(),
            transaction.getAmount().doubleValue(),
            transaction.getDescription() != null ? transaction.getDescription() : "",
            LocalDateTime.now().format(COBOL_DATE_FORMAT)
        );
        
        Files.writeString(filePath, line);
        logger.info("Arquivo de entrada COBOL criado: {}", fileName);
        
        return fileName;
    }
    
    /**
     * Executa o programa COBOL como processo externo
     */
    private ProcessResult executeCobolProgram(String inputFile) throws IOException, InterruptedException {
        // Verifica se o programa COBOL existe
        Path programPath = Paths.get(cobolProgramPath);
        if (!Files.exists(programPath)) {
            logger.warn("Programa COBOL não encontrado em: {}. Usando simulação.", cobolProgramPath);
            return simulateCobolExecution(inputFile);
        }
        
        ProcessBuilder processBuilder = new ProcessBuilder(
            cobolProgramPath,
            inputFile,
            cobolDataDirectory
        );
        
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();
        
        // Captura saída
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }
        
        int exitCode = process.waitFor();
        logger.info("Programa COBOL executado com código de saída: {}", exitCode);
        
        return new ProcessResult(exitCode, output.toString());
    }
    
    /**
     * Simula execução do COBOL quando o programa não está disponível
     */
    private ProcessResult simulateCobolExecution(String inputFile) throws IOException {
        // Lê o arquivo de entrada
        String content = Files.readString(Paths.get(inputFile));
        String[] parts = content.split("\\|");
        
        if (parts.length >= 3) {
            String accountNumber = parts[0].trim();
            String transactionType = parts[1].trim();
            
            // Normaliza o valor antes de fazer parse (pode ter vírgula dependendo da localização)
            String amountStr = normalizeNumericString(parts[2].trim());
            double amount = Double.parseDouble(amountStr);
            
            // Simula processamento
            String outputFile = cobolDataDirectory + "/output_" + 
                extractTransactionId(inputFile) + ".dat";
            
            // Simula novo saldo (exemplo: 1000.00 + crédito ou - débito)
            double newBalance = 1000.00;
            if ("CREDIT".equals(transactionType)) {
                newBalance += amount;
            } else if ("DEBIT".equals(transactionType)) {
                newBalance -= amount;
            }
            
            String outputLine = String.format("%-20s|%015.2f|%015.2f|SUCCESS|Transação processada com sucesso",
                accountNumber, amount, newBalance);
            
            Files.writeString(Paths.get(outputFile), outputLine);
            logger.info("Simulação COBOL concluída. Arquivo de saída: {}", outputFile);
        }
        
        return new ProcessResult(0, "Simulação executada com sucesso");
    }
    
    /**
     * Lê o arquivo de saída gerado pelo COBOL
     */
    private TransactionResult readCobolOutputFile(String transactionId) throws IOException {
        String outputFile = cobolDataDirectory + "/output_" + transactionId + ".dat";
        Path filePath = Paths.get(outputFile);
        
        if (!Files.exists(filePath)) {
            throw new IOException("Arquivo de saída COBOL não encontrado: " + outputFile);
        }
        
        String content = Files.readString(filePath);
        logger.debug("Conteúdo do arquivo COBOL: {}", content);
        
        String[] parts = content.split("\\|");
        
        if (parts.length >= 5) {
            String accountNumber = parts[0].trim();
            
            // Normaliza formato numérico (substitui vírgula por ponto e remove espaços)
            String rawAmount = parts[1].trim();
            String rawBalance = parts[2].trim();
            
            logger.debug("Valores brutos do COBOL - amount: '{}', balance: '{}'", rawAmount, rawBalance);
            
            String amountStr = normalizeNumericString(rawAmount);
            String balanceStr = normalizeNumericString(rawBalance);
            
            logger.debug("Valores normalizados - amount: '{}', balance: '{}'", amountStr, balanceStr);
            
            try {
                BigDecimal amount = new BigDecimal(amountStr);
                BigDecimal newBalance = new BigDecimal(balanceStr);
                String status = parts[3].trim();
                String message = parts.length > 4 ? parts[4].trim() : "Processado";
                
                logger.info("Transação processada com sucesso - Amount: {}, New Balance: {}", amount, newBalance);
                return new TransactionResult(transactionId, status, amount, newBalance, message);
            } catch (NumberFormatException e) {
                logger.error("Erro ao converter número. Valor original amount: '{}', normalizado: '{}'. Valor original balance: '{}', normalizado: '{}'", 
                    rawAmount, amountStr, rawBalance, balanceStr);
                throw new IOException("Erro ao converter valores numéricos do arquivo COBOL. Valor: '" + rawAmount + "' -> '" + amountStr + "'. Erro: " + e.getMessage(), e);
            }
        }
        
        throw new IOException("Formato inválido no arquivo de saída COBOL. Partes encontradas: " + parts.length);
    }
    
    /**
     * Normaliza string numérica substituindo vírgula por ponto e removendo espaços e zeros à esquerda
     * Exemplo: "000000000100,50" -> "100.50"
     */
    private String normalizeNumericString(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "0";
        }
        
        // Remove todos os espaços
        String normalized = value.trim().replaceAll("\\s+", "");
        
        // Substitui vírgula por ponto (formato brasileiro -> formato internacional)
        normalized = normalized.replace(',', '.');
        
        // Remove zeros à esquerda da parte inteira
        if (normalized.contains(".")) {
            int dotIndex = normalized.indexOf('.');
            String intPart = normalized.substring(0, dotIndex);
            String decPart = normalized.substring(dotIndex + 1);
            
            // Remove zeros à esquerda da parte inteira
            intPart = intPart.replaceAll("^0+", "");
            if (intPart.isEmpty()) {
                intPart = "0";
            }
            
            normalized = intPart + "." + decPart;
        } else {
            // Remove zeros à esquerda
            normalized = normalized.replaceAll("^0+", "");
            if (normalized.isEmpty()) {
                normalized = "0";
            }
        }
        
        logger.debug("Normalização: '{}' -> '{}'", value, normalized);
        return normalized;
    }
    
    /**
     * Limpa arquivos temporários
     */
    private void cleanupTempFiles(String transactionId) {
        try {
            Files.deleteIfExists(Paths.get(cobolDataDirectory + "/input_" + transactionId + ".dat"));
            Files.deleteIfExists(Paths.get(cobolDataDirectory + "/output_" + transactionId + ".dat"));
        } catch (IOException e) {
            logger.warn("Erro ao limpar arquivos temporários: {}", e.getMessage());
        }
    }
    
    /**
     * Extrai ID da transação do nome do arquivo
     */
    private String extractTransactionId(String fileName) {
        int start = fileName.lastIndexOf("_") + 1;
        int end = fileName.lastIndexOf(".");
        return fileName.substring(start, end);
    }
    
    /**
     * Classe interna para resultado do processo
     */
    private static class ProcessResult {
        final int exitCode;
        final String output;
        
        ProcessResult(int exitCode, String output) {
            this.exitCode = exitCode;
            this.output = output;
        }
    }
    
    /**
     * Classe para resultado da transação
     */
    public static class TransactionResult {
        private final String transactionId;
        private final String status;
        private final BigDecimal amount;
        private final BigDecimal newBalance;
        private final String message;
        
        public TransactionResult(String transactionId, String status, 
                                BigDecimal amount, BigDecimal newBalance, String message) {
            this.transactionId = transactionId;
            this.status = status;
            this.amount = amount;
            this.newBalance = newBalance;
            this.message = message;
        }
        
        public String getTransactionId() { return transactionId; }
        public String getStatus() { return status; }
        public BigDecimal getAmount() { return amount; }
        public BigDecimal getNewBalance() { return newBalance; }
        public String getMessage() { return message; }
    }
}

