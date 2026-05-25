package com.finance.manager.service;

import com.finance.manager.dto.request.TransactionRequest;
import com.finance.manager.dto.request.UpdateTransactionRequest;
import com.finance.manager.dto.response.MessageResponse;
import com.finance.manager.dto.response.TransactionListResponse;
import com.finance.manager.dto.response.TransactionResponse;
import com.finance.manager.entity.Category;
import com.finance.manager.entity.Transaction;
import com.finance.manager.entity.TransactionType;
import com.finance.manager.entity.User;
import com.finance.manager.exception.BadRequestException;
import com.finance.manager.exception.ResourceNotFoundException;
import com.finance.manager.repository.CategoryRepository;
import com.finance.manager.repository.TransactionRepository;
import com.finance.manager.repository.UserRepository;
import com.finance.manager.service.impl.TransactionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock private TransactionRepository transactionRepository;
    @Mock private UserRepository userRepository;
    @Mock private CategoryRepository categoryRepository;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private User user;
    private Category category;
    private Transaction transaction;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).username("test@example.com").build();
        category = Category.builder().id(1L).name("Salary").type(TransactionType.INCOME).custom(false).build();
        transaction = Transaction.builder()
                .id(1L).amount(new BigDecimal("5000.00"))
                .date(LocalDate.now().minusDays(1))
                .category(category).description("Test").user(user).build();
    }

    @Test
    void createTransaction_success() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(categoryRepository.findByNameAndUser(anyString(), any())).thenReturn(Optional.of(category));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);

        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("5000.00"));
        request.setDate(LocalDate.now().minusDays(1));
        request.setCategory("Salary");
        request.setDescription("Test");

        TransactionResponse response = transactionService.createTransaction("test@example.com", request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getAmount()).isEqualByComparingTo("5000.00");
        assertThat(response.getType()).isEqualTo(TransactionType.INCOME);
    }

    @Test
    void createTransaction_futureDate_throwsBadRequest() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));

        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("100.00"));
        request.setDate(LocalDate.now().plusDays(1));
        request.setCategory("Salary");

        assertThatThrownBy(() -> transactionService.createTransaction("test@example.com", request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("future date");
    }

    @Test
    void createTransaction_invalidCategory_throwsNotFound() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(categoryRepository.findByNameAndUser(anyString(), any())).thenReturn(Optional.empty());

        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("100.00"));
        request.setDate(LocalDate.now());
        request.setCategory("NonExistent");

        assertThatThrownBy(() -> transactionService.createTransaction("test@example.com", request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getTransactions_returnsFilteredList() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(transactionRepository.findByUserWithFilters(any(), any(), any(), any()))
                .thenReturn(List.of(transaction));

        TransactionListResponse response = transactionService.getTransactions(
                "test@example.com", null, null, null);

        assertThat(response.getTransactions()).hasSize(1);
    }

    @Test
    void updateTransaction_success() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(transactionRepository.findByIdAndUser(anyLong(), any())).thenReturn(Optional.of(transaction));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);

        UpdateTransactionRequest request = new UpdateTransactionRequest();
        request.setAmount(new BigDecimal("6000.00"));

        TransactionResponse response = transactionService.updateTransaction("test@example.com", 1L, request);

        assertThat(response).isNotNull();
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void updateTransaction_notFound_throwsNotFound() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(transactionRepository.findByIdAndUser(anyLong(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.updateTransaction("test@example.com", 99L, new UpdateTransactionRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteTransaction_success() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(transactionRepository.findByIdAndUser(anyLong(), any())).thenReturn(Optional.of(transaction));

        MessageResponse response = transactionService.deleteTransaction("test@example.com", 1L);

        assertThat(response.getMessage()).isEqualTo("Transaction deleted successfully");
        verify(transactionRepository).delete(transaction);
    }

    @Test
    void deleteTransaction_notFound_throwsNotFound() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(transactionRepository.findByIdAndUser(anyLong(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.deleteTransaction("test@example.com", 99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
