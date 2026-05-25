package com.finance.manager.service;
import com.finance.manager.dto.request.TransactionRequest;
import com.finance.manager.dto.request.UpdateTransactionRequest;
import com.finance.manager.dto.response.MessageResponse;
import com.finance.manager.dto.response.TransactionListResponse;
import com.finance.manager.dto.response.TransactionResponse;
import java.time.LocalDate;

public interface TransactionService {
    TransactionResponse createTransaction(String username, TransactionRequest request);
    TransactionListResponse getTransactions(String username, LocalDate startDate, LocalDate endDate, Long categoryId);
    TransactionResponse updateTransaction(String username, Long id, UpdateTransactionRequest request);
    MessageResponse deleteTransaction(String username, Long id);
}
