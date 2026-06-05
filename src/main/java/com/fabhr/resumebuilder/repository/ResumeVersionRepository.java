package com.fabhr.resumebuilder.repository;

import com.fabhr.resumebuilder.entity.ResumeVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResumeVersionRepository extends JpaRepository<ResumeVersion, Long> {

    List<ResumeVersion> findByResumeIdOrderByVersionNumberDesc(Long resumeId);

    Optional<ResumeVersion> findTopByResumeIdOrderByVersionNumberDesc(Long resumeId);

    void deleteByResume_Id(Long resumeId);
}
