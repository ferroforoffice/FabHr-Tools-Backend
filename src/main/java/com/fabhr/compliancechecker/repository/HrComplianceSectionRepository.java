package com.fabhr.compliancechecker.repository;

import com.fabhr.compliancechecker.entity.HrComplianceSectionScore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HrComplianceSectionRepository
        extends JpaRepository<HrComplianceSectionScore, Long> {

    List<HrComplianceSectionScore> findByReportId(Long reportId);
}
