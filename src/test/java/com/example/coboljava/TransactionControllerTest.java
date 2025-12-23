package com.example.coboljava;

import com.example.coboljava.dto.TransactionRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testProcessCreditTransaction() throws Exception {
        TransactionRequest request = new TransactionRequest();
        request.setAccountNumber("12345678901234567890");
        request.setTransactionType("CREDIT");
        request.setAmount(new BigDecimal("100.50"));
        request.setDescription("Teste de crédito");

        mockMvc.perform(post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").exists())
                .andExpect(jsonPath("$.status").exists());
    }

    @Test
    void testProcessDebitTransaction() throws Exception {
        TransactionRequest request = new TransactionRequest();
        request.setAccountNumber("12345678901234567890");
        request.setTransactionType("DEBIT");
        request.setAmount(new BigDecimal("50.25"));
        request.setDescription("Teste de débito");

        mockMvc.perform(post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionId").exists());
    }

    @Test
    void testInvalidTransactionType() throws Exception {
        TransactionRequest request = new TransactionRequest();
        request.setAccountNumber("12345678901234567890");
        request.setTransactionType("INVALID");
        request.setAmount(new BigDecimal("100.00"));

        mockMvc.perform(post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}

