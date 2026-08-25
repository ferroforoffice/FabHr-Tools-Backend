package com.fabhr.compliancechecker.repository;

import com.fabhr.compliancechecker.entity.HrComplianceReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HrComplianceReportRepository
        extends JpaRepository<HrComplianceReport, Long> {
}
