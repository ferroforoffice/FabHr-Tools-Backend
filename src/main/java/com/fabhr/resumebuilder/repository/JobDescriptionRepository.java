package com.fabhr.resumebuilder.repository;

import com.fabhr.resumebuilder.entity.JobDescription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobDescriptionRepository extends JpaRepository<JobDescription, Long> {

    List<JobDescription> findByResumeIdOrderByCreatedAtDesc(Long resumeId);

    void deleteByResume_Id(Long resumeId);
}
