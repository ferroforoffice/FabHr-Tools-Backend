package com.fabhr.resumebuilder.config;

import com.fabhr.resumebuilder.entity.ResumeTemplate;
import com.fabhr.resumebuilder.entity.TemplateCategory;
import com.fabhr.resumebuilder.repository.ResumeTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TemplateSeedRunner implements ApplicationRunner {

    private final ResumeTemplateRepository templateRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (templateRepository.count() > 0) {
            return;
        }
        List<ResumeTemplate> seeds = List.of(
                template("Modern Professional", TemplateCategory.MODERN, "modern-pro",
                        "/resume-layouts/modern-pro.png", 88,
                        "Clean two-column layout with accent sidebar — ideal for tech roles."),
                template("Minimal Clarity", TemplateCategory.MINIMAL, "minimal-clear",
                        "/resume-layouts/minimal-clear.png", 92,
                        "Single-column, whitespace-forward design for maximum readability."),
                template("Corporate Executive", TemplateCategory.CORPORATE, "corporate-exec",
                        "/resume-layouts/corporate-exec.png", 85,
                        "Traditional serif headings suited for finance and consulting."),
                template("Creative Portfolio", TemplateCategory.CREATIVE, "creative-portfolio",
                        "/resume-layouts/creative-portfolio.png", 72,
                        "Bold typography and color blocks for designers and marketers."),
                template("ATS Optimized", TemplateCategory.ATS_FRIENDLY, "ats-optimized",
                        "/resume-layouts/ats-optimized.png", 98,
                        "Plain structure parsed reliably by applicant tracking systems."),
                template("Modern Slate", TemplateCategory.MODERN, "modern-slate",
                        "/resume-layouts/modern-slate.png", 90,
                        "Indigo accents with structured sections — premium SaaS feel."),
                template("Minimal Mono", TemplateCategory.MINIMAL, "minimal-mono",
                        "/resume-layouts/minimal-mono.png", 94,
                        "Monochrome, ATS-safe layout with subtle dividers."),
                template("Corporate Classic", TemplateCategory.CORPORATE, "corporate-classic",
                        "/resume-layouts/corporate-classic.png", 87,
                        "Timeless business resume with clear hierarchy.")
        );
        templateRepository.saveAll(seeds);
    }

    private static ResumeTemplate template(String name, TemplateCategory category, String layoutKey,
                                           String thumb, int ats, String desc) {
        return ResumeTemplate.builder()
                .name(name)
                .category(category)
                .layoutKey(layoutKey)
                .thumbnailUrl(thumb)
                .atsFriendliness(ats)
                .description(desc)
                .active(true)
                .build();
    }
}
