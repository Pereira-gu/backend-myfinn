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

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.api.myfinn.dto.DashboardResponseDTO;
import java.time.YearMonth;
import java.time.LocalDateTime;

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

    public DashboardResponseDTO getDashboardData(User loggedUser, int month, int year, int page, int size) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDateTime startDate = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endDate = yearMonth.atEndOfMonth().atTime(23, 59, 59);

        List<Transaction> allMonthTransactions = transactionRepository.findByUserIdAndActiveTrueAndDateBetween(loggedUser.getId(), startDate, endDate);
        int income = allMonthTransactions.stream().filter(t -> t.getType().equals("income")).mapToInt(Transaction::getValueCents).sum();
        int outcome = allMonthTransactions.stream().filter(t -> t.getType().equals("outcome")).mapToInt(Transaction::getValueCents).sum();
        int balance = income - outcome;

        Pageable pageable = PageRequest.of(page, size);
        Page<Transaction> pagedTransactions = transactionRepository.findByUserIdAndActiveTrueAndDateBetweenOrderByDateDesc(loggedUser.getId(), startDate, endDate, pageable);

        Page<TransactionResponseDTO> transactionsPage = pagedTransactions.map(this::convertToResponseDTO);

        return new DashboardResponseDTO(income, outcome, balance, transactionsPage);
    }

    public void togglePaymentStatus(UUID id, User loggedUser) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transação não encontrada."));
        if (!transaction.getUser().getId().equals(loggedUser.getId())) {
            throw new IllegalArgumentException("Permissão negada.");
        }

        transaction.setIsPaid(!transaction.getIsPaid());
        transactionRepository.save(transaction);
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