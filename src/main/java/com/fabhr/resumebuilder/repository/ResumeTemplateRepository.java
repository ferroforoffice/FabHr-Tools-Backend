package com.fabhr.resumebuilder.repository;

import com.fabhr.resumebuilder.entity.ResumeTemplate;
import com.fabhr.resumebuilder.entity.TemplateCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResumeTemplateRepository extends JpaRepository<ResumeTemplate, Long> {

    Optional<ResumeTemplate> findByLayoutKey(String layoutKey);

    List<ResumeTemplate> findByActiveTrueOrderByCategoryAscNameAsc();

    List<ResumeTemplate> findByCategoryAndActiveTrueOrderByNameAsc(TemplateCategory category);
}
