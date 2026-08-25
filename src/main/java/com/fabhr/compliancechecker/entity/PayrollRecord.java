package com.fabhr.compliancechecker.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "payslip_summary")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", referencedColumnName = "employee_id")
    private Employee employee;

    @Column(name = "payroll_month", nullable = false)
    private LocalDate payrollMonth;

    @Column(name = "pay_period")
    private String payPeriod;

    @Column(name = "salary_template")
    private String salaryTemplate;

    @Column(name = "tax_regime")
    private String taxRegime;

    // ── Fixed Earnings ────────────────────────────────────────────────────────
    @Column(name = "basic_salary", precision = 15, scale = 2)
    private BigDecimal basicSalary;

    @Column(name = "hra", precision = 15, scale = 2)
    private BigDecimal houseRentAllowance;

    @Column(name = "bonus_percentage", precision = 5, scale = 2)
    private BigDecimal bonusPercentage;   // null when basicSalary > 210000

    // ── Variable Pay ──────────────────────────────────────────────────────────
    @Column(name = "performance_incentive", precision = 15, scale = 2)
    private BigDecimal performanceIncentive;

    @Column(name = "sales_incentive", precision = 15, scale = 2)
    private BigDecimal salesIncentive;

    @Column(name = "retention_bonus", precision = 15, scale = 2)
    private BigDecimal retentionBonus;

    @Column(name = "joining_bonus", precision = 15, scale = 2)
    private BigDecimal joiningBonus;

    @Column(name = "shift_allowance", precision = 15, scale = 2)
    private BigDecimal shiftAllowance;

    @Column(name = "overtime_pay", precision = 15, scale = 2)
    private BigDecimal overtimePay;

    @Column(name = "night_shift", precision = 15, scale = 2)
    private BigDecimal nightShift;

    @Column(name = "project_allowance", precision = 15, scale = 2)
    private BigDecimal projectAllowance;

    // ── Flexible Benefits ─────────────────────────────────────────────────────
    @Column(name = "lta", precision = 15, scale = 2)
    private BigDecimal lta;

    @Column(name = "flexi_benefit_plan", precision = 15, scale = 2)
    private BigDecimal flexiBenefitPlan;

    @Column(name = "internet_reimbursement", precision = 15, scale = 2)
    private BigDecimal internetReimbursement;

    @Column(name = "mobile_reimbursement", precision = 15, scale = 2)
    private BigDecimal mobileReimbursement;

    @Column(name = "other_reimbursements", precision = 15, scale = 2)
    private BigDecimal otherReimbursements;

    // ── Statutory ─────────────────────────────────────────────────────────────
    @Column(name = "epf_applicable")
    private boolean epfApplicable;

    @Column(name = "esic_applicable")
    private boolean esicApplicable;

    @Column(name = "professional_tax_applicable")
    private boolean professionalTaxApplicable;

    @Column(name = "pt_state")
    private String ptState;

    @Column(name = "lwf_applicable")
    private boolean lwfApplicable;

    // ── Employer Contributions (CTC only) ─────────────────────────────────────
    @Column(name = "employer_pf", precision = 15, scale = 2)
    private BigDecimal employerPf;

    @Column(name = "employer_esic", precision = 15, scale = 2)
    private BigDecimal employerEsic;

    @Column(name = "gratuity_provision", precision = 15, scale = 2)
    private BigDecimal gratuityProvision;

    @Column(name = "health_insurance", precision = 15, scale = 2)
    private BigDecimal healthInsurance;

    @Column(name = "nps_contribution", precision = 15, scale = 2)
    private BigDecimal npsContribution;

    // ── Other Deductions ──────────────────────────────────────────────────────
    @Column(name = "other_deduction_type")
    private String otherDeductionType;

    @Column(name = "other_deduction_amount", precision = 15, scale = 2)
    private BigDecimal otherDeductionAmount;

    // ── Computed Totals (persisted for audit) ─────────────────────────────────
    @Column(name = "gross_earnings", precision = 15, scale = 2)
    private BigDecimal grossEarnings;

    @Column(name = "total_deductions", precision = 15, scale = 2)
    private BigDecimal totalDeductions;

    @Column(name = "net_salary", precision = 15, scale = 2)
    private BigDecimal netSalary;

    @Column(name = "monthly_ctc", precision = 15, scale = 2)
    private BigDecimal monthlyCTC;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
