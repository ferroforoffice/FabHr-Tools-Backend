package com.fabhr.resumebuilder.mapper;

import com.fabhr.resumebuilder.dto.*;
import com.fabhr.resumebuilder.entity.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public final class ResumeMapper {

    private ResumeMapper() {}

    public static ResumeSummaryDto toSummary(Resume resume) {
        ResumeTemplate template = resume.getTemplate();
        return new ResumeSummaryDto(
                resume.getId(),
                resume.getTitle(),
                resume.getStatus(),
                template != null ? template.getName() : null,
                template != null ? template.getLayoutKey() : null,
                resume.getAtsScore(),
                resume.getUpdatedAt(),
                resume.getCreatedAt()
        );
    }

    public static ResumeDetailDto toDetail(Resume resume) {
        ResumeTemplate template = resume.getTemplate();
        return new ResumeDetailDto(
                resume.getId(),
                resume.getTitle(),
                resume.getStatus(),
                template != null ? template.getId() : null,
                template != null ? template.getName() : null,
                template != null ? template.getLayoutKey() : null,
                resume.getAtsScore(),
                resume.getContentJson(),
                parseSectionOrder(resume.getSectionOrder()),
                resume.getPublicSlug(),
                resume.getUpdatedAt(),
                resume.getCreatedAt()
        );
    }

    public static TemplateDto toTemplate(ResumeTemplate template) {
        return new TemplateDto(
                template.getId(),
                template.getName(),
                template.getCategory(),
                template.getLayoutKey(),
                template.getThumbnailUrl(),
                template.getAtsFriendliness(),
                template.getDescription()
        );
    }

    public static ResumeVersionDto toVersion(ResumeVersion version) {
        return new ResumeVersionDto(
                version.getId(),
                version.getVersionNumber(),
                version.getLabel(),
                version.getContentJson(),
                version.getCreatedAt()
        );
    }

    public static ATSAnalysisDto toAts(ATSAnalysis analysis) {
        return new ATSAnalysisDto(
                analysis.getId(),
                analysis.getScore(),
                analysis.getMissingSkills() != null ? analysis.getMissingSkills() : List.of(),
                analysis.getSuggestions() != null ? analysis.getSuggestions() : List.of(),
                analysis.getMatchedKeywordsSummary(),
                analysis.getAnalyzedAt()
        );
    }

    public static JobDescriptionDto toJobDescription(JobDescription jd) {
        return new JobDescriptionDto(
                jd.getId(),
                jd.getResume() != null ? jd.getResume().getId() : null,
                jd.getFileName(),
                jd.getMimeType(),
                jd.getExtractedKeywords() != null ? jd.getExtractedKeywords() : List.of(),
                jd.getCreatedAt()
        );
    }

    public static List<String> parseSectionOrder(String json) {
        if (json == null || json.isBlank()) {
            return defaultSectionOrder();
        }
        String inner = json.trim();
        if (inner.startsWith("[")) {
            inner = inner.substring(1, inner.endsWith("]") ? inner.length() - 1 : inner.length());
        }
        if (inner.isBlank()) {
            return defaultSectionOrder();
        }
        return Arrays.stream(inner.split(","))
                .map(s -> s.trim().replace("\"", ""))
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public static String serializeSectionOrder(List<String> order) {
        List<String> values = order != null && !order.isEmpty() ? order : defaultSectionOrder();
        return values.stream()
                .map(s -> "\"" + s + "\"")
                .collect(Collectors.joining(",", "[", "]"));
    }

    public static List<String> defaultSectionOrder() {
        return List.of(
                "personalInfo", "summary", "experience", "education", "skills",
                "projects", "certifications", "languages", "achievements", "customSections"
        );
    }
}
