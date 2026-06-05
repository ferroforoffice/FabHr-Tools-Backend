package com.fabhr.resumebuilder.service;

import com.fabhr.resumebuilder.dto.TemplateDto;
import com.fabhr.resumebuilder.entity.TemplateCategory;
import com.fabhr.resumebuilder.mapper.ResumeMapper;
import com.fabhr.resumebuilder.repository.ResumeTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TemplateService {

    private final ResumeTemplateRepository templateRepository;

    @Transactional(readOnly = true)
    public List<TemplateDto> list(String category, String search) {
        List<TemplateDto> all = (category != null && !category.isBlank())
                ? templateRepository.findByCategoryAndActiveTrueOrderByNameAsc(
                        TemplateCategory.valueOf(category.toUpperCase())).stream()
                        .map(ResumeMapper::toTemplate).toList()
                : templateRepository.findByActiveTrueOrderByCategoryAscNameAsc().stream()
                        .map(ResumeMapper::toTemplate).toList();
        if (search == null || search.isBlank()) {
            return all;
        }
        String q = search.toLowerCase();
        return all.stream()
                .filter(t -> t.name().toLowerCase().contains(q)
                        || t.layoutKey().toLowerCase().contains(q))
                .toList();
    }
}
