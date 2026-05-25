package com.finance.manager.service;
import com.finance.manager.dto.request.SavingsGoalRequest;
import com.finance.manager.dto.request.UpdateSavingsGoalRequest;
import com.finance.manager.dto.response.MessageResponse;
import com.finance.manager.dto.response.SavingsGoalListResponse;
import com.finance.manager.dto.response.SavingsGoalResponse;

public interface SavingsGoalService {
    SavingsGoalResponse createGoal(String username, SavingsGoalRequest request);
    SavingsGoalListResponse getAllGoals(String username);
    SavingsGoalResponse getGoal(String username, Long id);
    SavingsGoalResponse updateGoal(String username, Long id, UpdateSavingsGoalRequest request);
    MessageResponse deleteGoal(String username, Long id);
}
