package com.api.myfinn.controller;

import com.api.myfinn.dto.TransactionRequestDTO;
import com.api.myfinn.dto.TransactionResponseDTO;
import com.api.myfinn.model.User;
import com.api.myfinn.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    // ROTA PARA CRIAR TRANSAÇÃO (POST /transactions)
    @PostMapping
    public ResponseEntity<TransactionResponseDTO> createTransaction(
            @RequestBody @Valid TransactionRequestDTO data,
            @AuthenticationPrincipal User loggedUser
    ) {
        TransactionResponseDTO createdTransaction = transactionService.createTransaction(data, loggedUser);
        return ResponseEntity.ok(createdTransaction);
    }

    // ROTA PARA LISTAR TRANSAÇÕES (GET /transactions)
    @GetMapping
    public ResponseEntity<List<TransactionResponseDTO>> getUserTransactions(
            @AuthenticationPrincipal User loggedUser
    ) {
        List<TransactionResponseDTO> transactions = transactionService.getUserTransactions(loggedUser);
        return ResponseEntity.ok(transactions);
    }
}