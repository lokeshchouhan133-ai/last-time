package com.finance.manager.service;

import com.finance.manager.dto.request.SavingsGoalRequest;
import com.finance.manager.dto.request.UpdateSavingsGoalRequest;
import com.finance.manager.dto.response.MessageResponse;
import com.finance.manager.dto.response.SavingsGoalListResponse;
import com.finance.manager.dto.response.SavingsGoalResponse;
import com.finance.manager.entity.SavingsGoal;
import com.finance.manager.entity.TransactionType;
import com.finance.manager.entity.User;
import com.finance.manager.exception.ResourceNotFoundException;
import com.finance.manager.repository.SavingsGoalRepository;
import com.finance.manager.repository.TransactionRepository;
import com.finance.manager.repository.UserRepository;
import com.finance.manager.service.impl.SavingsGoalServiceImpl;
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
class SavingsGoalServiceImplTest {

    @Mock private SavingsGoalRepository savingsGoalRepository;
    @Mock private UserRepository userRepository;
    @Mock private TransactionRepository transactionRepository;

    @InjectMocks
    private SavingsGoalServiceImpl savingsGoalService;

    private User user;
    private SavingsGoal goal;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).username("test@example.com").build();
        goal = SavingsGoal.builder()
                .id(1L).goalName("Emergency Fund")
                .targetAmount(new BigDecimal("5000.00"))
                .targetDate(LocalDate.now().plusMonths(6))
                .startDate(LocalDate.now().minusMonths(1))
                .user(user).build();
    }

    @Test
    void createGoal_success() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(savingsGoalRepository.save(any(SavingsGoal.class))).thenReturn(goal);
        when(transactionRepository.sumAmountByUserAndTypeAndDateAfter(any(), eq(TransactionType.INCOME), any()))
                .thenReturn(new BigDecimal("2000.00"));
        when(transactionRepository.sumAmountByUserAndTypeAndDateAfter(any(), eq(TransactionType.EXPENSE), any()))
                .thenReturn(new BigDecimal("500.00"));

        SavingsGoalRequest request = new SavingsGoalRequest();
        request.setGoalName("Emergency Fund");
        request.setTargetAmount(new BigDecimal("5000.00"));
        request.setTargetDate(LocalDate.now().plusMonths(6));

        SavingsGoalResponse response = savingsGoalService.createGoal("test@example.com", request);

        assertThat(response.getGoalName()).isEqualTo("Emergency Fund");
        assertThat(response.getCurrentProgress()).isEqualByComparingTo("1500.00");
        assertThat(response.getRemainingAmount()).isEqualByComparingTo("3500.00");
    }

    @Test
    void getAllGoals_returnsList() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(savingsGoalRepository.findByUser(user)).thenReturn(List.of(goal));
        when(transactionRepository.sumAmountByUserAndTypeAndDateAfter(any(), any(), any()))
                .thenReturn(BigDecimal.ZERO);

        SavingsGoalListResponse response = savingsGoalService.getAllGoals("test@example.com");

        assertThat(response.getGoals()).hasSize(1);
    }

    @Test
    void getGoal_success() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(savingsGoalRepository.findByIdAndUser(anyLong(), any())).thenReturn(Optional.of(goal));
        when(transactionRepository.sumAmountByUserAndTypeAndDateAfter(any(), any(), any()))
                .thenReturn(BigDecimal.ZERO);

        SavingsGoalResponse response = savingsGoalService.getGoal("test@example.com", 1L);

        assertThat(response.getId()).isEqualTo(1L);
    }

    @Test
    void getGoal_notFound_throwsNotFound() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(savingsGoalRepository.findByIdAndUser(anyLong(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> savingsGoalService.getGoal("test@example.com", 99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateGoal_success() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(savingsGoalRepository.findByIdAndUser(anyLong(), any())).thenReturn(Optional.of(goal));
        when(savingsGoalRepository.save(any(SavingsGoal.class))).thenReturn(goal);
        when(transactionRepository.sumAmountByUserAndTypeAndDateAfter(any(), any(), any()))
                .thenReturn(BigDecimal.ZERO);

        UpdateSavingsGoalRequest request = new UpdateSavingsGoalRequest();
        request.setTargetAmount(new BigDecimal("7000.00"));

        SavingsGoalResponse response = savingsGoalService.updateGoal("test@example.com", 1L, request);

        assertThat(response).isNotNull();
        verify(savingsGoalRepository).save(any(SavingsGoal.class));
    }

    @Test
    void deleteGoal_success() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(savingsGoalRepository.findByIdAndUser(anyLong(), any())).thenReturn(Optional.of(goal));

        MessageResponse response = savingsGoalService.deleteGoal("test@example.com", 1L);

        assertThat(response.getMessage()).isEqualTo("Goal deleted successfully");
        verify(savingsGoalRepository).delete(goal);
    }

    @Test
    void progressPercentage_cappedAt100() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(savingsGoalRepository.findByIdAndUser(anyLong(), any())).thenReturn(Optional.of(goal));
        // Income far exceeds target
        when(transactionRepository.sumAmountByUserAndTypeAndDateAfter(any(), eq(TransactionType.INCOME), any()))
                .thenReturn(new BigDecimal("20000.00"));
        when(transactionRepository.sumAmountByUserAndTypeAndDateAfter(any(), eq(TransactionType.EXPENSE), any()))
                .thenReturn(BigDecimal.ZERO);

        SavingsGoalResponse response = savingsGoalService.getGoal("test@example.com", 1L);

        assertThat(response.getProgressPercentage()).isEqualTo(100.0);
        assertThat(response.getRemainingAmount()).isEqualByComparingTo("0.00");
    }
}
