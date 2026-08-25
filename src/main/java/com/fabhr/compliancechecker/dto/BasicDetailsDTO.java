package com.fabhr.compliancechecker.dto;


import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class BasicDetailsDTO {

    @NotBlank(message = "Employee ID is required")
    private String employeeId;

    @NotBlank(message = "Employee Name is required")
    private String employeeName;

    @NotNull(message = "Joining Date is required")
    private LocalDate joiningDate;

    @NotBlank(message = "Department is required")
    private String department;

    @NotBlank(message = "Designation is required")
    private String designation;

    @NotBlank(message = "Branch / Location is required")
    private String branchLocation;

    private String reportingManager;

    private String employeeCategory; // Permanent, Contract, etc.

    private String employmentType;   // Full Time, Part Time, etc.

    private String employeeStatus;   // Active, Inactive

    @NotBlank(message = "PAN Number is required")
    @Pattern(regexp = "[A-Z]{5}[0-9]{4}[A-Z]{1}", message = "Invalid PAN Number format")
    private String panNumber;

    @NotBlank(message = "PF Number is required")
    private String pfNumber;

    // Payroll Settings
    @NotNull(message = "Payroll Month is required")
    private LocalDate payrollMonth;

    private String payPeriod;        // Monthly, Weekly, etc.

    private String salaryTemplate;  // MNC Template, etc.

    private String taxRegime;        // Old Regime, New Regime
}
