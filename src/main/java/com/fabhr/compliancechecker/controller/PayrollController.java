package com.fabhr.compliancechecker.controller;

import com.fabhr.compliancechecker.dto.PayrollRequestDTO;
import com.fabhr.compliancechecker.dto.PayslipResponseDTO;
import com.fabhr.compliancechecker.service.PayrollService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Payroll REST API
 *
 * POST   /api/v1/payroll/process               → process payroll & generate payslip
 * GET    /api/v1/payroll/{employeeId}/{month}   → get payslip for a month  (month=2026-05)
 * GET    /api/v1/payroll/{employeeId}/history   → all payslips for employee
 */
@RestController
@RequestMapping("/api/v1/payroll")
@RequiredArgsConstructor
public class PayrollController {

    private final PayrollService payrollService;

    // ── Process Payroll ───────────────────────────────────────────────────────

    /**
     * Process payroll for an employee.
     *
     * BUSINESS RULE enforced:
     *   If earnings.basicSalary > 210,000 → bonusPercentage must be null or 0;
     *   otherwise HTTP 400 is returned with a descriptive error message.
     *
     * @param request full payroll input (basic details + earnings + deductions)
     * @return generated payslip
     */
    @PostMapping("/process")
    public ResponseEntity<PayslipResponseDTO> processPayroll(
            @Valid @RequestBody PayrollRequestDTO request) {
        PayslipResponseDTO payslip = payrollService.processPayroll(request);
        return ResponseEntity.ok(payslip);
    }

    // ── Get Single Payslip ────────────────────────────────────────────────────

    /**
     * @param employeeId employee's business ID (e.g. "dfdgtg")
     * @param month      payroll month in yyyy-MM format (e.g. "2026-05")
     */
    @GetMapping("/{employeeId}/{month}")
    public ResponseEntity<PayslipResponseDTO> getPayslip(
            @PathVariable String employeeId,
            @PathVariable String month) {
        return ResponseEntity.ok(payrollService.getPayslip(employeeId, month));
    }

    // ── Get Payslip History ───────────────────────────────────────────────────

    /**
     * Returns all processed payslips for an employee, newest first.
     */
    @GetMapping("/{employeeId}/history")
    public ResponseEntity<List<PayslipResponseDTO>> getPayslipHistory(
            @PathVariable String employeeId) {
        return ResponseEntity.ok(payrollService.getPayslipHistory(employeeId));
    }
}
