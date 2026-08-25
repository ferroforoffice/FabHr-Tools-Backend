package com.fabhr.compliancechecker.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "hr_compliance_audit")
@Data
public class HrComplianceAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Company Details
    private String companyName;
    private String industryType;
    private String companySize;
    private String location;
    private Integer numberOfEmployees;
    private String businessType;

    // HR Details
    private Boolean dedicatedHrDepartment;
    private Boolean usePayrollSoftware;

    // Contact Details
    private String fullName;
    private String email;
    private String phone;

    // PF Compliance
    private String pfRegistered;
    private String pfDepositedOnTime;

    // ESIC Compliance
    private String esicRegistered;
    private String esicDepositedOnTime;

    // Payroll & Salary
    private String salaryDisbursedOnTime;
    private String minimumWagesPaid;

    // TDS
    private String tdsDeducted;
    private String tdsReturnsFiled;

    // Employee Records
    private String appointmentLettersMaintained;
    private String employeeRegisterMaintained;

    // Workplace Policies
    private String poshPolicy;
    private String leavePoliciesDefined;
    private String fnfProcessDefined;

    // Audit Readiness
    private String auditRecordsReady;

    // Final Scores
    private Double overallCompliancePercentage;
    private Integer overallScore;

}
