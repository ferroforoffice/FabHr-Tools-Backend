package com.fabhr.compliancechecker.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class PayslipResponseDTO {

    // Header
    private String companyName;
    private String payrollPeriod;   // e.g. "2026-05"
    private String status;          // ACTIVE / INACTIVE

    // Employee Info
    private String employeeName;
    private String employeeId;
    private String designation;
    private String department;
    private String joiningDate;
    private String taxRegime;
    private String panNumber;
    private String pfNumber;

    // CTC Summary
    private BigDecimal monthlyCTC;
    private BigDecimal standardGross;

    // Earnings Breakdown
    private BigDecimal basicSalary;
    private BigDecimal houseRentAllowance;
    private BigDecimal allowances;              // shift + overtime + night + project
    private BigDecimal fbpAndReimbursements;    // FBP + internet + mobile + LTA + other
    private BigDecimal grossEarnings;

    // Deduction Breakdown
    private BigDecimal providentFund;
    private BigDecimal professionalTax;
    private BigDecimal labourWelfareFund;
    private BigDecimal incomeTaxTDS;
    private BigDecimal totalDeductions;

    // Net Pay
    private BigDecimal netSalaryInHand;
    private String netSalaryInWords;
}
