package com.fabhr.resumebuilder.service;

import com.fabhr.resumebuilder.dto.CreateResumeRequest;
import com.fabhr.resumebuilder.dto.ImportResumeTextRequest;
import com.fabhr.resumebuilder.dto.ResumeDetailDto;
import com.fabhr.resumebuilder.entity.Resume;
import com.fabhr.resumebuilder.exception.BadRequestException;
import com.fabhr.resumebuilder.mapper.ResumeMapper;
import com.fabhr.resumebuilder.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class ResumeImportService {

    private static final int MIN_TEXT_LENGTH = 80;
    private static final String DEFAULT_LAYOUT = "ats-optimized";

    private final AIService aiService;
    private final JobDescriptionService jobDescriptionService;
    private final ResumeService resumeService;
    private final ResumeRepository resumeRepository;

    @Transactional
    public ResumeDetailDto createFromText(ImportResumeTextRequest request) {
        return createFromPlainText(
                request.text(),
                request.layoutKey(),
                request.title(),
                "Pasted resume");
    }

    @Transactional
    public ResumeDetailDto createFromFile(MultipartFile file, String layoutKey, String title) throws Exception {
        String text = extractText(file);
        String name = file.getOriginalFilename() != null ? file.getOriginalFilename() : "Uploaded resume";
        return createFromPlainText(text, layoutKey, title, name);
    }

    @Transactional
    public ResumeDetailDto importIntoResume(Long resumeId, String text, String sourceName) {
        validateText(text);
        Map<String, Object> parsed = ResumeContentNormalizer.normalize(aiService.parseResumeFromPlainText(text));
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new com.fabhr.resumebuilder.exception.ResourceNotFoundException(
                        "Resume not found: " + resumeId));
        resume.setContentJson(parsed);
        applyTitleFromContent(resume, parsed, null);
        resume = resumeRepository.save(resume);
        resumeService.saveVersion(resume.getId(), "Imported from " + sourceName);
        return ResumeMapper.toDetail(resume);
    }

    @Transactional
    public ResumeDetailDto importFileIntoResume(Long resumeId, MultipartFile file) throws Exception {
        String text = extractText(file);
        String name = file.getOriginalFilename() != null ? file.getOriginalFilename() : "Uploaded resume";
        return importIntoResume(resumeId, text, name);
    }

    private ResumeDetailDto createFromPlainText(
            String text, String layoutKey, String title, String sourceName) {
        validateText(text);
        Map<String, Object> parsed = ResumeContentNormalizer.normalize(aiService.parseResumeFromPlainText(text));
        String layout = layoutKey != null && !layoutKey.isBlank() ? layoutKey : DEFAULT_LAYOUT;
        String resolvedTitle = resolveTitle(title, parsed);
        ResumeDetailDto created = resumeService.create(new CreateResumeRequest(resolvedTitle, layout, false));
        Resume resume = resumeRepository.findById(created.id())
                .orElseThrow(() -> new com.fabhr.resumebuilder.exception.ResourceNotFoundException(
                        "Resume not found: " + created.id()));
        resume.setContentJson(parsed);
        applyTitleFromContent(resume, parsed, resolvedTitle);
        resume = resumeRepository.save(resume);
        resumeService.saveVersion(resume.getId(), "Imported from " + sourceName);
        return ResumeMapper.toDetail(resume);
    }

    private String extractText(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("No file uploaded");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BadRequestException("File must be 5 MB or smaller");
        }
        return jobDescriptionService.extractPlainText(file.getBytes(), file.getContentType());
    }

    private void validateText(String text) {
        if (text == null || text.trim().length() < MIN_TEXT_LENGTH) {
            throw new BadRequestException(
                    "Resume text is too short. Paste or upload at least " + MIN_TEXT_LENGTH + " characters.");
        }
    }

    @SuppressWarnings("unchecked")
    private String resolveTitle(String title, Map<String, Object> parsed) {
        if (title != null && !title.isBlank()) {
            return title.trim();
        }
        Object pi = parsed.get("personalInfo");
        if (pi instanceof Map<?, ?> map) {
            Object name = map.get("fullName");
            if (name != null && !String.valueOf(name).isBlank()) {
                return String.valueOf(name).trim() + " — Resume";
            }
        }
        return "Imported Resume";
    }

    @SuppressWarnings("unchecked")
    private void applyTitleFromContent(Resume resume, Map<String, Object> parsed, String explicitTitle) {
        if (explicitTitle != null && !explicitTitle.isBlank()) {
            resume.setTitle(explicitTitle.trim());
            return;
        }
        Object pi = parsed.get("personalInfo");
        if (pi instanceof Map<?, ?> map) {
            Object name = map.get("fullName");
            if (name != null && !String.valueOf(name).isBlank()) {
                String base = String.valueOf(name).trim();
                if (!resume.getTitle().contains(base)) {
                    resume.setTitle(base + " — Resume");
                }
            }
        }
    }
}
