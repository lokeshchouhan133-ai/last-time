package com.finance.manager.controller;

import com.finance.manager.dto.request.SavingsGoalRequest;
import com.finance.manager.dto.request.UpdateSavingsGoalRequest;
import com.finance.manager.dto.response.MessageResponse;
import com.finance.manager.dto.response.SavingsGoalListResponse;
import com.finance.manager.dto.response.SavingsGoalResponse;
import com.finance.manager.service.SavingsGoalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for savings goal management operations.
 */
@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class SavingsGoalController {

    private final SavingsGoalService savingsGoalService;

    /**
     * Creates a new savings goal for the authenticated user.
     */
    @PostMapping
    public ResponseEntity<SavingsGoalResponse> createGoal(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SavingsGoalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savingsGoalService.createGoal(userDetails.getUsername(), request));
    }

    /**
     * Returns all savings goals for the authenticated user.
     */
    @GetMapping
    public ResponseEntity<SavingsGoalListResponse> getAllGoals(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(savingsGoalService.getAllGoals(userDetails.getUsername()));
    }

    /**
     * Returns a single savings goal by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<SavingsGoalResponse> getGoal(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        return ResponseEntity.ok(savingsGoalService.getGoal(userDetails.getUsername(), id));
    }

    /**
     * Updates target amount and/or target date of a savings goal.
     */
    @PutMapping("/{id}")
    public ResponseEntity<SavingsGoalResponse> updateGoal(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody UpdateSavingsGoalRequest request) {
        return ResponseEntity.ok(savingsGoalService.updateGoal(userDetails.getUsername(), id, request));
    }

    /**
     * Deletes a savings goal by ID.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteGoal(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        return ResponseEntity.ok(savingsGoalService.deleteGoal(userDetails.getUsername(), id));
    }
}
