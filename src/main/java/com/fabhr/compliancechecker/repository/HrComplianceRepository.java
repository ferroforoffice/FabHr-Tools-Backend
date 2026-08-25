package com.fabhr.compliancechecker.repository;

import com.fabhr.compliancechecker.entity.HrComplianceAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HrComplianceRepository extends JpaRepository<HrComplianceAudit, Long> {
}
