package com.finance.manager.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO for updating a savings goal.
 */
@Data
public class UpdateSavingsGoalRequest {

    @DecimalMin(value = "0.01", message = "Target amount must be positive")
    private BigDecimal targetAmount;

    @Future(message = "Target date must be a future date")
    private LocalDate targetDate;
}
