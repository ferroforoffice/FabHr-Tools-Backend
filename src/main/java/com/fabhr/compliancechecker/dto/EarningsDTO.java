package com.fabhr.compliancechecker.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class EarningsDTO {

    // ── Fixed Earnings ──────────────────────────────────────────────────────────

    @NotNull(message = "Basic Salary is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Basic Salary must be greater than 0")
    private BigDecimal basicSalary;

    @NotNull(message = "HRA is required")
    @DecimalMin(value = "0.0", message = "HRA cannot be negative")
    private BigDecimal houseRentAllowance;

    /**
     * Bonus Percentage – BUSINESS RULE:
     * If basicSalary > 210,000 the bonus is NOT allowed (must be null / 0).
     * Validation is enforced in the service layer.
     */
    private BigDecimal bonusPercentage;

    // ── Variable Pay ─────────────────────────────────────────────────────────────

    @DecimalMin(value = "0.0", message = "Performance Incentive cannot be negative")
    private BigDecimal performanceIncentive;

    @DecimalMin(value = "0.0", message = "Sales Incentive cannot be negative")
    private BigDecimal salesIncentive;

    @DecimalMin(value = "0.0", message = "Retention Bonus cannot be negative")
    private BigDecimal retentionBonus;

    @DecimalMin(value = "0.0", message = "Joining Bonus cannot be negative")
    private BigDecimal joiningBonus;

    @DecimalMin(value = "0.0", message = "Shift Allowance cannot be negative")
    private BigDecimal shiftAllowance;

    @DecimalMin(value = "0.0", message = "Overtime Pay cannot be negative")
    private BigDecimal overtimePay;

    @DecimalMin(value = "0.0", message = "Night Shift cannot be negative")
    private BigDecimal nightShift;

    @DecimalMin(value = "0.0", message = "Project Allowance cannot be negative")
    private BigDecimal projectAllowance;

    // ── Flexible Benefits & Reimbursements ───────────────────────────────────────

    @DecimalMin(value = "0.0", message = "LTA cannot be negative")
    private BigDecimal lta;

    @DecimalMin(value = "0.0", message = "FBP cannot be negative")
    private BigDecimal flexiBenefitPlan;

    @DecimalMin(value = "0.0", message = "Internet Reimbursement cannot be negative")
    private BigDecimal internetReimbursement;

    @DecimalMin(value = "0.0", message = "Mobile Reimbursement cannot be negative")
    private BigDecimal mobileReimbursement;

    @DecimalMin(value = "0.0", message = "Other Reimbursements cannot be negative")
    private BigDecimal otherReimbursements;
}