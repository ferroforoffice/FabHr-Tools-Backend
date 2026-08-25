package com.fabhr.compliancechecker.repository;

import com.fabhr.compliancechecker.entity.PayrollRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PayrollRecordRepository extends JpaRepository<PayrollRecord, Long> {

    /**
     * Find payroll for a given employee and payroll month (one record per month).
     */
    Optional<PayrollRecord> findByEmployee_EmployeeIdAndPayrollMonth(
            String employeeId, LocalDate payrollMonth);

    /**
     * All payroll records for an employee ordered by latest first.
     */
    List<PayrollRecord> findByEmployee_EmployeeIdOrderByPayrollMonthDesc(String employeeId);

    /**
     * All records for a given payroll month (batch run).
     */
    @Query("SELECT p FROM PayrollRecord p WHERE p.payrollMonth = :month")
    List<PayrollRecord> findAllByPayrollMonth(@Param("month") LocalDate month);

    /**
     * Check if payroll already processed for employee + month.
     */
    boolean existsByEmployee_EmployeeIdAndPayrollMonth(String employeeId, LocalDate payrollMonth);
}
