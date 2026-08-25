package com.fabhr.compliancechecker.service;

import com.fabhr.compliancechecker.util.NumberToWordsUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.fabhr.compliancechecker.dto.*;
import com.fabhr.compliancechecker.entity.*;
import com.fabhr.compliancechecker.exception.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import com.fabhr.compliancechecker.repository.*;
@Service
@RequiredArgsConstructor
public class PayrollService {

    // ── Business Rule Constant ────────────────────────────────────────────────
    private static final BigDecimal BONUS_SALARY_LIMIT = new BigDecimal("21000");

    private final EmployeeRepository employeeRepository;
    private final PayrollRecordRepository payrollRecordRepository;

    // ─────────────────────────────────────────────────────────────────────────
    // CREATE / PROCESS PAYROLL
    // ─────────────────────────────────────────────────────────────────────────

    @Transactional
    public PayslipResponseDTO processPayroll(PayrollRequestDTO request) {

        BasicDetailsDTO bd = request.getBasicDetails();
        EarningsDTO     ed = request.getEarnings();
        DeductionsDTO   dd = request.getDeductions();

        // ── 1. Bonus validation ───────────────────────────────────────────────
        validateBonus(ed);

        // ── 2. Duplicate payroll check ────────────────────────────────────────
        if (payrollRecordRepository.existsByEmployee_EmployeeIdAndPayrollMonth(
                bd.getEmployeeId(), bd.getPayrollMonth())) {
            throw new PayrollBusinessException(
                    "Payroll already processed for employee " + bd.getEmployeeId()
                            + " for month " + bd.getPayrollMonth());
        }

        // ── 2b. Duplicate PAN check ──────────────────────────────────────────
        java.util.Optional<Employee> existingEmpOpt = employeeRepository.findByEmployeeId(bd.getEmployeeId());
        if (existingEmpOpt.isEmpty()) {
            if (employeeRepository.existsByPanNumber(bd.getPanNumber())) {
                throw new PayrollBusinessException(
                        "Duplicate PAN: PAN Number " + bd.getPanNumber()
                                + " is already registered for another employee.");
            }
        } else {
            Employee existingEmp = existingEmpOpt.get();
            if (!existingEmp.getPanNumber().equalsIgnoreCase(bd.getPanNumber())) {
                if (employeeRepository.existsByPanNumber(bd.getPanNumber())) {
                    throw new PayrollBusinessException(
                            "Duplicate PAN: PAN Number " + bd.getPanNumber()
                                    + " is already registered for another employee.");
                }
            }
        }

        // ── 3. Upsert employee ────────────────────────────────────────────────
        Employee employee = employeeRepository.findByEmployeeId(bd.getEmployeeId())
                .orElseGet(Employee::new);

        employee.setEmployeeId(bd.getEmployeeId());
        employee.setEmployeeName(bd.getEmployeeName());
        employee.setJoiningDate(bd.getJoiningDate());
        employee.setDepartment(bd.getDepartment());
        employee.setDesignation(bd.getDesignation());
        employee.setBranchLocation(bd.getBranchLocation());
        employee.setReportingManager(bd.getReportingManager());
        employee.setEmployeeCategory(bd.getEmployeeCategory());
        employee.setEmploymentType(bd.getEmploymentType());
        employee.setEmployeeStatus(bd.getEmployeeStatus());
        employee.setPanNumber(bd.getPanNumber());
        employee.setPfNumber(bd.getPfNumber());
        employee = employeeRepository.save(employee);

        // ── 4. Compute salary figures ─────────────────────────────────────────
        BigDecimal grossEarnings = computeGross(ed);

        BigDecimal employeePf   = dd.isEpfApplicable()
                ? ed.getBasicSalary().multiply(new BigDecimal("0.12")).setScale(0, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal pt    = dd.isProfessionalTaxApplicable()
                ? computeProfessionalTax(grossEarnings, dd.getPtState())
                : BigDecimal.ZERO;

        BigDecimal lwf   = dd.isLabourWelfareFundApplicable()
                ? computeLWF(dd.getPtState())
                : BigDecimal.ZERO;

        BigDecimal tds   = computeTDS(grossEarnings, ed.getBasicSalary(), bd.getTaxRegime(),
                employeePf, dd.getNpsContribution());

        BigDecimal totalDeductions = employeePf
                .add(pt)
                .add(lwf)
                .add(tds)
                .add(safe(dd.getOtherDeductionAmount()));

        BigDecimal netSalary = grossEarnings.subtract(totalDeductions);

        // CTC = gross + employer contributions
        BigDecimal monthlyCTC = grossEarnings
                .add(safe(dd.getEmployerPf()))
                .add(safe(dd.getEmployerEsic()))
                .add(safe(dd.getGratuityProvision()))
                .add(safe(dd.getHealthInsurance()))
                .add(safe(dd.getNpsContribution()));

        // ── 5. Persist payroll record ─────────────────────────────────────────
        PayrollRecord record = PayrollRecord.builder()
                .employee(employee)
                .payrollMonth(bd.getPayrollMonth())
                .payPeriod(bd.getPayPeriod())
                .salaryTemplate(bd.getSalaryTemplate())
                .taxRegime(bd.getTaxRegime())
                .basicSalary(ed.getBasicSalary())
                .houseRentAllowance(ed.getHouseRentAllowance())
                .bonusPercentage(ed.getBonusPercentage())
                .performanceIncentive(safe(ed.getPerformanceIncentive()))
                .salesIncentive(safe(ed.getSalesIncentive()))
                .retentionBonus(safe(ed.getRetentionBonus()))
                .joiningBonus(safe(ed.getJoiningBonus()))
                .shiftAllowance(safe(ed.getShiftAllowance()))
                .overtimePay(safe(ed.getOvertimePay()))
                .nightShift(safe(ed.getNightShift()))
                .projectAllowance(safe(ed.getProjectAllowance()))
                .lta(safe(ed.getLta()))
                .flexiBenefitPlan(safe(ed.getFlexiBenefitPlan()))
                .internetReimbursement(safe(ed.getInternetReimbursement()))
                .mobileReimbursement(safe(ed.getMobileReimbursement()))
                .otherReimbursements(safe(ed.getOtherReimbursements()))
                .epfApplicable(dd.isEpfApplicable())
                .esicApplicable(dd.isEsicApplicable())
                .professionalTaxApplicable(dd.isProfessionalTaxApplicable())
                .ptState(dd.getPtState())
                .lwfApplicable(dd.isLabourWelfareFundApplicable())
                .employerPf(safe(dd.getEmployerPf()))
                .employerEsic(safe(dd.getEmployerEsic()))
                .gratuityProvision(safe(dd.getGratuityProvision()))
                .healthInsurance(safe(dd.getHealthInsurance()))
                .npsContribution(safe(dd.getNpsContribution()))
                .otherDeductionType(dd.getOtherDeductionType())
                .otherDeductionAmount(safe(dd.getOtherDeductionAmount()))
                .grossEarnings(grossEarnings)
                .totalDeductions(totalDeductions)
                .netSalary(netSalary)
                .monthlyCTC(monthlyCTC)
                .build();

        payrollRecordRepository.save(record);

        // ── 6. Build payslip response ─────────────────────────────────────────
        return buildPayslip(employee, record, employeePf, pt, lwf, tds,
                totalDeductions, netSalary, monthlyCTC, grossEarnings);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // GET PAYSLIP (by employee + month)
    // ─────────────────────────────────────────────────────────────────────────

    public PayslipResponseDTO getPayslip(String employeeId, String yearMonth) {
        // yearMonth format: "2026-05"
        java.time.LocalDate month = java.time.LocalDate.parse(yearMonth + "-01");

        PayrollRecord record = payrollRecordRepository
                .findByEmployee_EmployeeIdAndPayrollMonth(employeeId, month)
                .orElseThrow(() -> new PayrollBusinessException(
                        "No payroll record found for " + employeeId + " / " + yearMonth));

        Employee emp = record.getEmployee();

        // Re-derive computed deduction items from record
        BigDecimal epf  = record.isEpfApplicable()
                ? record.getBasicSalary().multiply(new BigDecimal("0.12")).setScale(0, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        BigDecimal pt   = record.isProfessionalTaxApplicable()
                ? computeProfessionalTax(record.getGrossEarnings(), record.getPtState())
                : BigDecimal.ZERO;
        BigDecimal lwf  = record.isLwfApplicable()
                ? computeLWF(record.getPtState())
                : BigDecimal.ZERO;
        BigDecimal tds  = record.getTotalDeductions()
                .subtract(epf).subtract(pt).subtract(lwf)
                .subtract(safe(record.getOtherDeductionAmount()));

        return buildPayslip(emp, record, epf, pt, lwf, tds,
                record.getTotalDeductions(), record.getNetSalary(),
                record.getMonthlyCTC(), record.getGrossEarnings());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // LIST PAYSLIPS FOR EMPLOYEE
    // ─────────────────────────────────────────────────────────────────────────

    public List<PayslipResponseDTO> getPayslipHistory(String employeeId) {
        return payrollRecordRepository
                .findByEmployee_EmployeeIdOrderByPayrollMonthDesc(employeeId)
                .stream()
                .map(r -> getPayslip(employeeId,
                        r.getPayrollMonth().format(DateTimeFormatter.ofPattern("yyyy-MM"))))
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PRIVATE HELPERS
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * BUSINESS RULE: If Basic Salary > 210,000 → Bonus NOT allowed.
     */
    private void validateBonus(EarningsDTO ed) {
        if (ed.getBonusPercentage() != null
                && ed.getBonusPercentage().compareTo(BigDecimal.ZERO) > 0
                && ed.getBasicSalary().compareTo(BONUS_SALARY_LIMIT) > 0) {
            throw new PayrollBusinessException(
                    "Bonus is not allowed when Basic Salary exceeds ₹2,10,000. "
                            + "Current Basic Salary: ₹" + ed.getBasicSalary());
        }
    }

    private BigDecimal computeGross(EarningsDTO ed) {
        BigDecimal allowances = safe(ed.getShiftAllowance())
                .add(safe(ed.getOvertimePay()))
                .add(safe(ed.getNightShift()))
                .add(safe(ed.getProjectAllowance()))
                .add(safe(ed.getPerformanceIncentive()))
                .add(safe(ed.getSalesIncentive()))
                .add(safe(ed.getRetentionBonus()))
                .add(safe(ed.getJoiningBonus()));

        BigDecimal reimbursements = safe(ed.getFlexiBenefitPlan())
                .add(safe(ed.getInternetReimbursement()))
                .add(safe(ed.getMobileReimbursement()))
                .add(safe(ed.getLta()))
                .add(safe(ed.getOtherReimbursements()));

        return ed.getBasicSalary()
                .add(safe(ed.getHouseRentAllowance()))
                .add(allowances)
                .add(reimbursements);
    }

    /**
     * Simple PT slab for Maharashtra (₹200/month for salary > 10,000).
     * Extend with more states as needed.
     */
    private BigDecimal computeProfessionalTax(BigDecimal gross, String state) {
        if ("Maharashtra".equalsIgnoreCase(state)) {
            return gross.compareTo(new BigDecimal("10000")) > 0
                    ? new BigDecimal("200") : BigDecimal.ZERO;
        }
        return new BigDecimal("200"); // default flat
    }

    /** Maharashtra LWF = ₹25 per month for employee. */
    private BigDecimal computeLWF(String state) {
        return new BigDecimal("25");
    }

    /**
     * Simplified TDS / Income-Tax computation.
     * Full Old-Regime slab applied on annualised gross.
     */
    private BigDecimal computeTDS(BigDecimal monthlyGross, BigDecimal basicSalary,
                                  String taxRegime, BigDecimal epf, BigDecimal nps) {
        BigDecimal annualGross = monthlyGross.multiply(new BigDecimal("12"));

        // Standard deduction (Old Regime)
        BigDecimal standardDeduction = new BigDecimal("50000");
        // 80C: EPF (employee + assumed 1.5L max)
        BigDecimal deduction80C = epf.multiply(new BigDecimal("12"))
                .min(new BigDecimal("150000"));
        // 80CCD(2): NPS employer contribution
        BigDecimal deductionNPS = safe(nps).multiply(new BigDecimal("12"));

        BigDecimal taxableIncome = annualGross
                .subtract(standardDeduction)
                .subtract(deduction80C)
                .subtract(deductionNPS)
                .max(BigDecimal.ZERO);

        BigDecimal annualTax = computeOldRegimeTax(taxableIncome);
        // Add 4% health & education cess
        annualTax = annualTax.multiply(new BigDecimal("1.04")).setScale(0, RoundingMode.HALF_UP);

        return annualTax.divide(new BigDecimal("12"), 0, RoundingMode.HALF_UP);
    }

    private BigDecimal computeOldRegimeTax(BigDecimal income) {
        BigDecimal tax = BigDecimal.ZERO;
        // Slab: 0-2.5L = 0%, 2.5-5L = 5%, 5-10L = 20%, >10L = 30%
        BigDecimal slab1 = new BigDecimal("250000");
        BigDecimal slab2 = new BigDecimal("500000");
        BigDecimal slab3 = new BigDecimal("1000000");

        if (income.compareTo(slab1) <= 0) return BigDecimal.ZERO;

        if (income.compareTo(slab2) <= 0) {
            return income.subtract(slab1).multiply(new BigDecimal("0.05"));
        }
        tax = slab2.subtract(slab1).multiply(new BigDecimal("0.05"));

        if (income.compareTo(slab3) <= 0) {
            return tax.add(income.subtract(slab2).multiply(new BigDecimal("0.20")));
        }
        tax = tax.add(slab3.subtract(slab2).multiply(new BigDecimal("0.20")));
        tax = tax.add(income.subtract(slab3).multiply(new BigDecimal("0.30")));
        return tax;
    }

    private PayslipResponseDTO buildPayslip(
            Employee emp, PayrollRecord record,
            BigDecimal pf, BigDecimal pt, BigDecimal lwf, BigDecimal tds,
            BigDecimal totalDeductions, BigDecimal netSalary,
            BigDecimal monthlyCTC, BigDecimal grossEarnings) {

        BigDecimal allowances = safe(record.getShiftAllowance())
                .add(safe(record.getOvertimePay()))
                .add(safe(record.getNightShift()))
                .add(safe(record.getProjectAllowance()))
                .add(safe(record.getPerformanceIncentive()))
                .add(safe(record.getSalesIncentive()))
                .add(safe(record.getRetentionBonus()))
                .add(safe(record.getJoiningBonus()));

        BigDecimal fbpAndReimb = safe(record.getFlexiBenefitPlan())
                .add(safe(record.getInternetReimbursement()))
                .add(safe(record.getMobileReimbursement()))
                .add(safe(record.getLta()))
                .add(safe(record.getOtherReimbursements()));

        return PayslipResponseDTO.builder()
                .companyName("FabHr Enterprise")
                .payrollPeriod(record.getPayrollMonth().format(DateTimeFormatter.ofPattern("yyyy-MM")))
                .status(emp.getEmployeeStatus())
                .employeeName(emp.getEmployeeName())
                .employeeId(emp.getEmployeeId())
                .designation(emp.getDesignation())
                .department(emp.getDepartment())
                .joiningDate(emp.getJoiningDate() != null ? emp.getJoiningDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : null)
                .taxRegime(record.getTaxRegime())
                .panNumber(emp.getPanNumber())
                .pfNumber(emp.getPfNumber())
                .monthlyCTC(monthlyCTC)
                .standardGross(grossEarnings)
                .basicSalary(record.getBasicSalary())
                .houseRentAllowance(safe(record.getHouseRentAllowance()))
                .allowances(allowances)
                .fbpAndReimbursements(fbpAndReimb)
                .grossEarnings(grossEarnings)
                .providentFund(pf)
                .professionalTax(pt)
                .labourWelfareFund(lwf)
                .incomeTaxTDS(tds)
                .totalDeductions(totalDeductions)
                .netSalaryInHand(netSalary)
                .netSalaryInWords(NumberToWordsUtil.convert(netSalary))
                .build();
    }

    /** Null-safe BigDecimal helper. */
    private BigDecimal safe(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}
