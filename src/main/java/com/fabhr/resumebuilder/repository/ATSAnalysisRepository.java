package com.fabhr.resumebuilder.repository;

import com.fabhr.resumebuilder.entity.ATSAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ATSAnalysisRepository extends JpaRepository<ATSAnalysis, Long> {

    Optional<ATSAnalysis> findTopByResumeIdOrderByAnalyzedAtDesc(Long resumeId);

    List<ATSAnalysis> findByResumeIdOrderByAnalyzedAtDesc(Long resumeId);

    void deleteByResume_Id(Long resumeId);
}
