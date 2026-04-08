package com.api.myfinn.service;

import com.api.myfinn.dto.TransactionRequestDTO;
import com.api.myfinn.dto.TransactionResponseDTO;
import com.api.myfinn.model.Category;
import com.api.myfinn.model.Transaction;
import com.api.myfinn.model.User;
import com.api.myfinn.repository.CategoryRepository;
import com.api.myfinn.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    public TransactionResponseDTO createTransaction(TransactionRequestDTO data, User loggedUser) {
        Category category = categoryRepository.findById(data.categoryId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada."));
        if (!category.getUser().getId().equals(loggedUser.getId())) {
            throw new IllegalArgumentException("Você não tem permissão para usar esta categoria.");
        }
        Transaction transaction = new Transaction();
        transaction.setDescription(data.description());
        transaction.setValueCents(data.valueCents());
        transaction.setType(data.type());
        transaction.setDate(data.date());
        transaction.setIsPaid(data.isPaid());
        transaction.setUser(loggedUser);
        transaction.setCategory(category);
        Transaction savedTransaction = transactionRepository.save(transaction);
        return convertToResponseDTO(savedTransaction);
    }

    public List<TransactionResponseDTO> getUserTransactions(User loggedUser) {
        List<Transaction> transactions = transactionRepository.findByUserIdAndActiveTrue(loggedUser.getId());
        return transactions.stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    private TransactionResponseDTO convertToResponseDTO(Transaction transaction) {
        return new TransactionResponseDTO(
                transaction.getId(),
                transaction.getDescription(),
                transaction.getValueCents(),
                transaction.getType(),
                transaction.getDate(),
                transaction.getIsPaid(),
                transaction.getCategory().getId(),
                transaction.getCategory().getName()
        );
    }

    public TransactionResponseDTO updateTransaction(UUID id, TransactionRequestDTO data, User loggedUser) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transação não encontrada."));
        if (!transaction.getUser().getId().equals(loggedUser.getId())) {
            throw new IllegalArgumentException("Você não tem permissão para editar esta transação.");
        }
        Category category = categoryRepository.findById(data.categoryId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada."));
        transaction.setDescription(data.description());
        transaction.setValueCents(data.valueCents());
        transaction.setType(data.type());
        transaction.setDate(data.date());
        transaction.setIsPaid(data.isPaid());
        transaction.setCategory(category);
        return convertToResponseDTO(transactionRepository.save(transaction));
    }

    public void softDeleteTransaction(UUID id, User loggedUser) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transação não encontrada."));
        if (!transaction.getUser().getId().equals(loggedUser.getId())) {
            throw new IllegalArgumentException("Você não tem permissão para excluir esta transação.");
        }
        transaction.setActive(false);
        transactionRepository.save(transaction);
    }
}