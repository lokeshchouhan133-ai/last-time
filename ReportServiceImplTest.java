package com.finance.manager.service;

import com.finance.manager.dto.response.MonthlyReportResponse;
import com.finance.manager.dto.response.YearlyReportResponse;
import com.finance.manager.entity.TransactionType;
import com.finance.manager.entity.User;
import com.finance.manager.repository.TransactionRepository;
import com.finance.manager.repository.UserRepository;
import com.finance.manager.service.impl.ReportServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    @Mock private TransactionRepository transactionRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private ReportServiceImpl reportService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).username("test@example.com").build();
    }

    @Test
    void getMonthlyReport_returnsCorrectData() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(transactionRepository.sumByUserAndTypeAndYearAndMonth(any(), eq(TransactionType.INCOME), anyInt(), anyInt()))
                .thenReturn(List.of(new Object[]{"Salary", new BigDecimal("3000.00")}));
        when(transactionRepository.sumByUserAndTypeAndYearAndMonth(any(), eq(TransactionType.EXPENSE), anyInt(), anyInt()))
                .thenReturn(List.of(new Object[]{"Food", new BigDecimal("400.00")}));

        MonthlyReportResponse response = reportService.getMonthlyReport("test@example.com", 2024, 1);

        assertThat(response.getMonth()).isEqualTo(1);
        assertThat(response.getYear()).isEqualTo(2024);
        assertThat(response.getTotalIncome()).containsEntry("Salary", new BigDecimal("3000.00"));
        assertThat(response.getTotalExpenses()).containsEntry("Food", new BigDecimal("400.00"));
        assertThat(response.getNetSavings()).isEqualByComparingTo("2600.00");
    }

    @Test
    void getMonthlyReport_noTransactions_returnsZeroNetSavings() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(transactionRepository.sumByUserAndTypeAndYearAndMonth(any(), any(), anyInt(), anyInt()))
                .thenReturn(List.of());

        MonthlyReportResponse response = reportService.getMonthlyReport("test@example.com", 2024, 3);

        assertThat(response.getTotalIncome()).isEmpty();
        assertThat(response.getTotalExpenses()).isEmpty();
        assertThat(response.getNetSavings()).isEqualByComparingTo("0.00");
    }

    @Test
    void getYearlyReport_returnsCorrectData() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(transactionRepository.sumByUserAndTypeAndYear(any(), eq(TransactionType.INCOME), anyInt()))
                .thenReturn(List.of(new Object[]{"Salary", new BigDecimal("36000.00")}));
        when(transactionRepository.sumByUserAndTypeAndYear(any(), eq(TransactionType.EXPENSE), anyInt()))
                .thenReturn(List.of(
                        new Object[]{"Food", new BigDecimal("4800.00")},
                        new Object[]{"Rent", new BigDecimal("14400.00")}
                ));

        YearlyReportResponse response = reportService.getYearlyReport("test@example.com", 2024);

        assertThat(response.getYear()).isEqualTo(2024);
        assertThat(response.getTotalIncome()).containsEntry("Salary", new BigDecimal("36000.00"));
        assertThat(response.getNetSavings()).isEqualByComparingTo("16800.00");
    }

    @Test
    void getYearlyReport_negativeNetSavings() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));
        when(transactionRepository.sumByUserAndTypeAndYear(any(), eq(TransactionType.INCOME), anyInt()))
                .thenReturn(List.of(new Object[]{"Salary", new BigDecimal("1000.00")}));
        when(transactionRepository.sumByUserAndTypeAndYear(any(), eq(TransactionType.EXPENSE), anyInt()))
                .thenReturn(List.of(new Object[]{"Rent", new BigDecimal("2000.00")}));

        YearlyReportResponse response = reportService.getYearlyReport("test@example.com", 2024);

        assertThat(response.getNetSavings()).isEqualByComparingTo("-1000.00");
    }
}
