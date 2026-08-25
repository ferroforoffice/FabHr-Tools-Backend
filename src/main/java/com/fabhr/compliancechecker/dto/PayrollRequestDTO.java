package com.fabhr.compliancechecker.dto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PayrollRequestDTO {

    @NotNull(message = "Basic details are required")
    @Valid
    private BasicDetailsDTO basicDetails;

    @NotNull(message = "Earnings details are required")
    @Valid
    private EarningsDTO earnings;

    @NotNull(message = "Deductions details are required")
    @Valid
    private DeductionsDTO deductions;
}