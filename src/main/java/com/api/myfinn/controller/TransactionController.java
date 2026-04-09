package com.api.myfinn.controller;

import com.api.myfinn.dto.DashboardResponseDTO;
import com.api.myfinn.dto.TransactionRequestDTO;
import com.api.myfinn.dto.TransactionResponseDTO;
import com.api.myfinn.model.User;
import com.api.myfinn.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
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

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponseDTO> getDashboard(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            @RequestParam(defaultValue = "0") int page, // Começa na página 0
            @RequestParam(defaultValue = "5") int size, // Vamos pedir 5 transações por página
            @AuthenticationPrincipal User loggedUser
    ) {
        if (month == null) month = LocalDate.now().getMonthValue();
        if (year == null) year = LocalDate.now().getYear();

        DashboardResponseDTO dashboardData = transactionService.getDashboardData(loggedUser, month, year, page, size);
        return ResponseEntity.ok(dashboardData);
    }

    // Rota rápida que apenas muda o status da transação
    @PatchMapping("/{id}/pay")
    public ResponseEntity<Void> togglePaymentStatus(
            @PathVariable UUID id,
            @AuthenticationPrincipal User loggedUser
    ) {
        transactionService.togglePaymentStatus(id, loggedUser);
        return ResponseEntity.noContent().build();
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