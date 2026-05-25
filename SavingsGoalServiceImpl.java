package com.finance.manager.service.impl;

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
import com.finance.manager.service.SavingsGoalService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of SavingsGoalService handling savings goal CRUD and progress computation.
 */
@Service
@RequiredArgsConstructor
public class SavingsGoalServiceImpl implements SavingsGoalService {

    private final SavingsGoalRepository savingsGoalRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    @Override
    public SavingsGoalResponse createGoal(String username, SavingsGoalRequest request) {
        User user = getUser(username);

        LocalDate startDate = (request.getStartDate() != null) ? request.getStartDate() : LocalDate.now();

        SavingsGoal goal = SavingsGoal.builder()
                .goalName(request.getGoalName())
                .targetAmount(request.getTargetAmount())
                .targetDate(request.getTargetDate())
                .startDate(startDate)
                .user(user)
                .build();

        SavingsGoal saved = savingsGoalRepository.save(goal);
        return buildResponse(saved, user);
    }

    @Override
    public SavingsGoalListResponse getAllGoals(String username) {
        User user = getUser(username);
        List<SavingsGoalResponse> goals = savingsGoalRepository.findByUser(user).stream()
                .map(g -> buildResponse(g, user))
                .collect(Collectors.toList());
        return new SavingsGoalListResponse(goals);
    }

    @Override
    public SavingsGoalResponse getGoal(String username, Long id) {
        User user = getUser(username);
        SavingsGoal goal = savingsGoalRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found with id: " + id));
        return buildResponse(goal, user);
    }

    @Override
    public SavingsGoalResponse updateGoal(String username, Long id, UpdateSavingsGoalRequest request) {
        User user = getUser(username);
        SavingsGoal goal = savingsGoalRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found with id: " + id));

        if (request.getTargetAmount() != null) {
            goal.setTargetAmount(request.getTargetAmount());
        }
        if (request.getTargetDate() != null) {
            goal.setTargetDate(request.getTargetDate());
        }

        SavingsGoal updated = savingsGoalRepository.save(goal);
        return buildResponse(updated, user);
    }

    @Override
    public MessageResponse deleteGoal(String username, Long id) {
        User user = getUser(username);
        SavingsGoal goal = savingsGoalRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found with id: " + id));
        savingsGoalRepository.delete(goal);
        return new MessageResponse("Goal deleted successfully");
    }

    /**
     * Computes progress and builds the response DTO for a savings goal.
     * Progress = Total Income - Total Expenses since goal's start date.
     */
    private SavingsGoalResponse buildResponse(SavingsGoal goal, User user) {
        BigDecimal totalIncome = transactionRepository.sumAmountByUserAndTypeAndDateAfter(
                user, TransactionType.INCOME, goal.getStartDate());
        BigDecimal totalExpenses = transactionRepository.sumAmountByUserAndTypeAndDateAfter(
                user, TransactionType.EXPENSE, goal.getStartDate());

        BigDecimal progress = totalIncome.subtract(totalExpenses);
        if (progress.compareTo(BigDecimal.ZERO) < 0) {
            progress = BigDecimal.ZERO;
        }

        BigDecimal remaining = goal.getTargetAmount().subtract(progress);
        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            remaining = BigDecimal.ZERO;
        }

        double percentage = 0.0;
        if (goal.getTargetAmount().compareTo(BigDecimal.ZERO) > 0) {
            percentage = progress.divide(goal.getTargetAmount(), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue();
            if (percentage > 100.0) {
                percentage = 100.0;
            }
        }

        return SavingsGoalResponse.builder()
                .id(goal.getId())
                .goalName(goal.getGoalName())
                .targetAmount(goal.getTargetAmount())
                .targetDate(goal.getTargetDate())
                .startDate(goal.getStartDate())
                .currentProgress(progress.setScale(2, RoundingMode.HALF_UP))
                .progressPercentage(Math.round(percentage * 100.0) / 100.0)
                .remainingAmount(remaining.setScale(2, RoundingMode.HALF_UP))
                .build();
    }

    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }
}
