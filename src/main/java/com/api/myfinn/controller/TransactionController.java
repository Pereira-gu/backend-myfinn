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
import java.util.UUID;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @PostMapping
    public ResponseEntity<TransactionResponseDTO> createTransaction(
            @RequestBody @Valid TransactionRequestDTO data,
            @AuthenticationPrincipal User loggedUser
    ) {
        TransactionResponseDTO createdTransaction = transactionService.createTransaction(data, loggedUser);
        return ResponseEntity.ok(createdTransaction);
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponseDTO>> getUserTransactions(
            @AuthenticationPrincipal User loggedUser
    ) {
        List<TransactionResponseDTO> transactions = transactionService.getUserTransactions(loggedUser);
        return ResponseEntity.ok(transactions);
    }
    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponseDTO> updateTransaction(
            @PathVariable UUID id, // Pega o ID que vem na URL
            @RequestBody @Valid TransactionRequestDTO data,
            @AuthenticationPrincipal User loggedUser
    ) {
        TransactionResponseDTO updatedTransaction = transactionService.updateTransaction(id, data, loggedUser);
        return ResponseEntity.ok(updatedTransaction);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(
            @PathVariable UUID id,
            @AuthenticationPrincipal User loggedUser
    ) {
        transactionService.softDeleteTransaction(id, loggedUser);
        return ResponseEntity.noContent().build();
    }
}