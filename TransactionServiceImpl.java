package com.finance.manager.service.impl;

import com.finance.manager.dto.request.TransactionRequest;
import com.finance.manager.dto.request.UpdateTransactionRequest;
import com.finance.manager.dto.response.MessageResponse;
import com.finance.manager.dto.response.TransactionListResponse;
import com.finance.manager.dto.response.TransactionResponse;
import com.finance.manager.entity.Category;
import com.finance.manager.entity.Transaction;
import com.finance.manager.entity.User;
import com.finance.manager.exception.BadRequestException;
import com.finance.manager.exception.ResourceNotFoundException;
import com.finance.manager.repository.CategoryRepository;
import com.finance.manager.repository.TransactionRepository;
import com.finance.manager.repository.UserRepository;
import com.finance.manager.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of TransactionService handling transaction CRUD operations.
 */
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public TransactionResponse createTransaction(String username, TransactionRequest request) {
        User user = getUser(username);

        if (request.getDate().isAfter(LocalDate.now())) {
            throw new BadRequestException("Transaction date cannot be a future date");
        }

        Category category = categoryRepository.findByNameAndUser(request.getCategory(), user)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found: " + request.getCategory()));

        Transaction transaction = Transaction.builder()
                .amount(request.getAmount())
                .date(request.getDate())
                .category(category)
                .description(request.getDescription())
                .user(user)
                .build();

        Transaction saved = transactionRepository.save(transaction);
        return toResponse(saved);
    }

    @Override
    public TransactionListResponse getTransactions(String username, LocalDate startDate,
                                                   LocalDate endDate, Long categoryId) {
        User user = getUser(username);

        // Fetch all user transactions then filter in-memory to avoid JPQL null-param issues
        List<Transaction> all = transactionRepository.findByUserOrderByDateDesc(user);

        // Resolve category filter if provided
        Category categoryFilter = null;
        if (categoryId != null) {
            categoryFilter = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Category not found with id: " + categoryId));
        }

        final Category finalCategoryFilter = categoryFilter;
        List<TransactionResponse> filtered = all.stream()
                .filter(t -> startDate == null || !t.getDate().isBefore(startDate))
                .filter(t -> endDate == null || !t.getDate().isAfter(endDate))
                .filter(t -> finalCategoryFilter == null || t.getCategory().getId()
                        .equals(finalCategoryFilter.getId()))
                .map(this::toResponse)
                .collect(Collectors.toList());

        return new TransactionListResponse(filtered);
    }

    @Override
    public TransactionResponse updateTransaction(String username, Long id,
                                                 UpdateTransactionRequest request) {
        User user = getUser(username);
        Transaction transaction = transactionRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transaction not found with id: " + id));

        if (request.getAmount() != null) {
            transaction.setAmount(request.getAmount());
        }
        if (request.getCategory() != null) {
            Category category = categoryRepository.findByNameAndUser(request.getCategory(), user)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Category not found: " + request.getCategory()));
            transaction.setCategory(category);
        }
        if (request.getDescription() != null) {
            transaction.setDescription(request.getDescription());
        }

        Transaction updated = transactionRepository.save(transaction);
        return toResponse(updated);
    }

    @Override
    public MessageResponse deleteTransaction(String username, Long id) {
        User user = getUser(username);
        Transaction transaction = transactionRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transaction not found with id: " + id));
        transactionRepository.delete(transaction);
        return new MessageResponse("Transaction deleted successfully");
    }

    private TransactionResponse toResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .amount(t.getAmount())
                .date(t.getDate())
                .category(t.getCategory().getName())
                .description(t.getDescription())
                .type(t.getCategory().getType())
                .build();
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }
}
