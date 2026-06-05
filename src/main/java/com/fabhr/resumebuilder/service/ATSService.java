package com.fabhr.resumebuilder.service;

import com.fabhr.resumebuilder.dto.ATSAnalysisDto;
import com.fabhr.resumebuilder.entity.ATSAnalysis;
import com.fabhr.resumebuilder.entity.JobDescription;
import com.fabhr.resumebuilder.entity.Resume;
import com.fabhr.resumebuilder.exception.BadRequestException;
import com.fabhr.resumebuilder.exception.ResourceNotFoundException;
import com.fabhr.resumebuilder.mapper.ResumeMapper;
import com.fabhr.resumebuilder.repository.ATSAnalysisRepository;
import com.fabhr.resumebuilder.repository.JobDescriptionRepository;
import com.fabhr.resumebuilder.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ATSService {

    private final ATSAnalysisRepository atsAnalysisRepository;
    private final ResumeRepository resumeRepository;
    private final JobDescriptionRepository jobDescriptionRepository;
    private final JobDescriptionService jobDescriptionService;
    private final AIService aiService;
    private final ResumeService resumeService;

    @Transactional
    public ATSAnalysisDto analyze(Long resumeId, Long jobDescriptionId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found: " + resumeId));
        JobDescription jd = jobDescriptionRepository.findById(jobDescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Job description not found"));
        if (jd.getResume() == null || !jd.getResume().getId().equals(resumeId)) {
            throw new BadRequestException("Job description does not belong to this resume");
        }
        String resumeText = flattenResumeContent(resume.getContentJson());
        List<String> jdKeywords = jd.getExtractedKeywords() != null
                ? jd.getExtractedKeywords()
                : jobDescriptionService.extractKeywords(jd.getRawText());
        Set<String> resumeTokens = tokenize(resumeText);
        List<String> matched = jdKeywords.stream().filter(resumeTokens::contains).toList();
        List<String> missing = jdKeywords.stream().filter(k -> !resumeTokens.contains(k)).toList();
        int score = jdKeywords.isEmpty() ? 70 : Math.min(100, (matched.size() * 100) / jdKeywords.size() + 20);
        List<String> suggestions = missing.stream()
                .limit(8)
                .map(skill -> "Add \"" + skill + "\" to skills or experience")
                .collect(Collectors.toList());
        ATSAnalysis analysis = ATSAnalysis.builder()
                .resume(resume)
                .jobDescription(jd)
                .score(score)
                .missingSkills(missing)
                .suggestions(suggestions)
                .matchedKeywordsSummary(matched.size() + " of " + jdKeywords.size() + " keywords matched")
                .build();
        resume.setAtsScore(score);
        resumeRepository.save(resume);
        return ResumeMapper.toAts(atsAnalysisRepository.save(analysis));
    }

    @Transactional(readOnly = true)
    public ATSAnalysisDto latest(Long resumeId) {
        return atsAnalysisRepository.findTopByResumeIdOrderByAnalyzedAtDesc(resumeId)
                .map(ResumeMapper::toAts)
                .orElseThrow(() -> new ResourceNotFoundException("No ATS analysis for resume: " + resumeId));
    }

    @Transactional
    public Resume optimizeForJd(Long resumeId, Long jobDescriptionId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found: " + resumeId));
        JobDescription jd = jobDescriptionRepository.findById(jobDescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Job description not found"));
        if (jd.getResume() == null || !jd.getResume().getId().equals(resumeId)) {
            throw new BadRequestException("Job description does not belong to this resume");
        }
        resumeService.saveVersion(resumeId, "Before JD optimization");
        Map<String, Object> updated = aiService.optimizeForJobDescription(
                new LinkedHashMap<>(resume.getContentJson()), jd.getRawText());
        resume.setContentJson(updated);
        resume.setStatus(com.fabhr.resumebuilder.entity.ResumeStatus.OPTIMIZED);
        resume = resumeRepository.save(resume);
        analyze(resumeId, jobDescriptionId);
        return resumeRepository.findById(resumeId).orElse(resume);
    }

    @SuppressWarnings("unchecked")
    private String flattenResumeContent(Map<String, Object> content) {
        if (content == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        Object summary = content.get("summary");
        if (summary != null) {
            sb.append(summary).append(' ');
        }
        appendListText(sb, content.get("skills"));
        appendMapList(sb, content.get("experience"), "description", "role");
        appendMapList(sb, content.get("education"), "degree", "institution");
        return sb.toString().toLowerCase();
    }

    private void appendListText(StringBuilder sb, Object skills) {
        if (skills instanceof List<?> list) {
            list.forEach(s -> sb.append(s).append(' '));
        }
    }

    private void appendMapList(StringBuilder sb, Object items, String... keys) {
        if (items instanceof List<?> list) {
            for (Object item : list) {
                if (item instanceof Map<?, ?> map) {
                    for (String key : keys) {
                        Object v = map.get(key);
                        if (v != null) {
                            sb.append(v).append(' ');
                        }
                    }
                }
            }
        }
    }

    private Set<String> tokenize(String text) {
        return Arrays.stream(text.split("\\W+"))
                .filter(t -> t.length() > 2)
                .collect(Collectors.toSet());
    }
}
