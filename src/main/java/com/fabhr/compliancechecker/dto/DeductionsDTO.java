package com.fabhr.compliancechecker.dto;

import jakarta.validation.constraints.DecimalMin;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class DeductionsDTO {

    // ── Statutory Applicability Toggles ──────────────────────────────────────────

    private boolean epfApplicable;

    private boolean esicApplicable;

    private boolean professionalTaxApplicable;

    /** State used to compute PT slab (e.g. "Maharashtra") */
    private String ptState;

    private boolean labourWelfareFundApplicable;

    // ── Employer Contributions (CTC Additions – do NOT affect net pay) ───────────

    @DecimalMin(value = "0.0", message = "Employer PF cannot be negative")
    private BigDecimal employerPf;

    @DecimalMin(value = "0.0", message = "Employer ESIC cannot be negative")
    private BigDecimal employerEsic;

    @DecimalMin(value = "0.0", message = "Gratuity Provision cannot be negative")
    private BigDecimal gratuityProvision;

    @DecimalMin(value = "0.0", message = "Health Insurance cannot be negative")
    private BigDecimal healthInsurance;

    @DecimalMin(value = "0.0", message = "NPS Contribution cannot be negative")
    private BigDecimal npsContribution;

    // ── Other Deductions ─────────────────────────────────────────────────────────

    /** Free-text label selected by user (e.g. "Other Deduction", "Loan Recovery") */
    private String otherDeductionType;

    @DecimalMin(value = "0.0", message = "Deduction amount cannot be negative")
    private BigDecimal otherDeductionAmount;
}
