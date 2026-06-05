package com.fabhr.resumebuilder.service;

import com.fabhr.resumebuilder.dto.*;
import com.fabhr.resumebuilder.entity.Resume;
import com.fabhr.resumebuilder.entity.ResumeStatus;
import com.fabhr.resumebuilder.entity.ResumeTemplate;
import com.fabhr.resumebuilder.entity.ResumeVersion;
import com.fabhr.resumebuilder.exception.ResourceNotFoundException;
import com.fabhr.resumebuilder.mapper.ResumeMapper;
import com.fabhr.resumebuilder.repository.ATSAnalysisRepository;
import com.fabhr.resumebuilder.repository.JobDescriptionRepository;
import com.fabhr.resumebuilder.repository.ResumeRepository;
import com.fabhr.resumebuilder.repository.ResumeTemplateRepository;
import com.fabhr.resumebuilder.repository.ResumeVersionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final ResumeTemplateRepository templateRepository;
    private final ResumeVersionRepository versionRepository;
    private final ATSAnalysisRepository atsAnalysisRepository;
    private final JobDescriptionRepository jobDescriptionRepository;
    private final SampleResumeDataService sampleDataService;

    @Transactional(readOnly = true)
    public List<ResumeSummaryDto> list(String search, String status, String sort) {
        List<Resume> resumes = (search != null && !search.isBlank())
                ? resumeRepository.searchByTitle(search.trim())
                : resumeRepository.findAllWithTemplate();
        if (status != null && !status.isBlank()) {
            ResumeStatus st = ResumeStatus.valueOf(status.toUpperCase());
            resumes = resumes.stream().filter(r -> r.getStatus() == st).toList();
        }
        resumes = new ArrayList<>(resumes);
        if ("title".equalsIgnoreCase(sort)) {
            resumes.sort(Comparator.comparing(Resume::getTitle, String.CASE_INSENSITIVE_ORDER));
        } else if ("ats".equalsIgnoreCase(sort)) {
            resumes.sort(Comparator.comparing(r -> r.getAtsScore() != null ? r.getAtsScore() : 0, Comparator.reverseOrder()));
        } else {
            resumes.sort(Comparator.comparing(Resume::getUpdatedAt, Comparator.reverseOrder()));
        }
        return resumes.stream().map(ResumeMapper::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public ResumeDetailDto get(Long id) {
        return ResumeMapper.toDetail(findResume(id));
    }

    @Transactional(readOnly = true)
    public ResumeDetailDto getBySlug(String slug) {
        Resume resume = resumeRepository.findByPublicSlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Public resume not found"));
        return ResumeMapper.toDetail(resume);
    }

    @Transactional
    public ResumeDetailDto create(CreateResumeRequest request) {
        ResumeTemplate template = templateRepository.findByLayoutKey(request.layoutKey())
                .orElseThrow(() -> new ResourceNotFoundException("Template not found: " + request.layoutKey()));
        Map<String, Object> content = request.useSampleData()
                ? sampleDataService.buildSampleContent()
                : sampleDataService.buildSampleContent();
        if (!request.useSampleData()) {
            content = new LinkedHashMap<>();
            content.put("personalInfo", Map.of(
                    "fullName", "", "jobTitle", "", "email", "", "phone", "",
                    "location", "", "linkedin", "", "website", ""
            ));
            content.put("summary", "");
            content.put("experience", List.of());
            content.put("education", List.of());
            content.put("skills", List.of());
            content.put("projects", List.of());
            content.put("certifications", List.of());
            content.put("languages", List.of());
            content.put("achievements", List.of());
            content.put("customSections", List.of());
        }
        Resume resume = Resume.builder()
                .title(request.title())
                .status(ResumeStatus.DRAFT)
                .template(template)
                .contentJson(content)
                .sectionOrder(ResumeMapper.serializeSectionOrder(ResumeMapper.defaultSectionOrder()))
                .atsScore(72)
                .build();
        resume = resumeRepository.save(resume);
        saveVersion(resume, "Initial version");
        return ResumeMapper.toDetail(resume);
    }

    @Transactional
    public ResumeDetailDto update(Long id, UpdateResumeRequest request) {
        Resume resume = findResume(id);
        if (request.title() != null) {
            resume.setTitle(request.title());
        }
        if (request.status() != null) {
            resume.setStatus(request.status());
        }
        if (request.contentJson() != null) {
            resume.setContentJson(request.contentJson());
        }
        if (request.sectionOrder() != null) {
            resume.setSectionOrder(ResumeMapper.serializeSectionOrder(request.sectionOrder()));
        }
        if (request.atsScore() != null) {
            resume.setAtsScore(request.atsScore());
        }
        resume = resumeRepository.save(resume);
        return ResumeMapper.toDetail(resume);
    }

    @Transactional
    public ResumeDetailDto autosave(Long id, UpdateResumeRequest request) {
        return update(id, request);
    }

    @Transactional
    public ResumeDetailDto rename(Long id, RenameResumeRequest request) {
        Resume resume = findResume(id);
        resume.setTitle(request.title());
        return ResumeMapper.toDetail(resumeRepository.save(resume));
    }

    @Transactional
    public void delete(Long id) {
        if (!resumeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Resume not found: " + id);
        }
        atsAnalysisRepository.deleteByResume_Id(id);
        jobDescriptionRepository.deleteByResume_Id(id);
        versionRepository.deleteByResume_Id(id);
        resumeRepository.deleteById(id);
    }

    @Transactional
    public ResumeDetailDto duplicate(Long id) {
        Resume source = findResume(id);
        Resume copy = Resume.builder()
                .title(source.getTitle() + " (Copy)")
                .status(ResumeStatus.DRAFT)
                .template(source.getTemplate())
                .contentJson(new LinkedHashMap<>(source.getContentJson()))
                .sectionOrder(source.getSectionOrder())
                .atsScore(source.getAtsScore())
                .build();
        copy = resumeRepository.save(copy);
        saveVersion(copy, "Duplicated from #" + source.getId());
        return ResumeMapper.toDetail(copy);
    }

    @Transactional
    public String enablePublicLink(Long id) {
        Resume resume = findResume(id);
        if (resume.getPublicSlug() == null) {
            resume.setPublicSlug("r-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
            resumeRepository.save(resume);
        }
        return resume.getPublicSlug();
    }

    @Transactional
    public ResumeVersionDto saveVersion(Long resumeId, String label) {
        Resume resume = findResume(resumeId);
        return saveVersion(resume, label);
    }

    private ResumeVersionDto saveVersion(Resume resume, String label) {
        int next = versionRepository.findTopByResumeIdOrderByVersionNumberDesc(resume.getId())
                .map(v -> v.getVersionNumber() + 1)
                .orElse(1);
        ResumeVersion version = ResumeVersion.builder()
                .resume(resume)
                .versionNumber(next)
                .label(label != null ? label : "Version " + next)
                .contentJson(new LinkedHashMap<>(resume.getContentJson()))
                .build();
        return ResumeMapper.toVersion(versionRepository.save(version));
    }

    @Transactional(readOnly = true)
    public List<ResumeVersionDto> listVersions(Long resumeId) {
        return versionRepository.findByResumeIdOrderByVersionNumberDesc(resumeId).stream()
                .map(ResumeMapper::toVersion)
                .toList();
    }

    @Transactional
    public ResumeDetailDto restoreVersion(Long resumeId, Long versionId) {
        Resume resume = findResume(resumeId);
        ResumeVersion version = versionRepository.findById(versionId)
                .orElseThrow(() -> new ResourceNotFoundException("Version not found"));
        if (!version.getResume().getId().equals(resumeId)) {
            throw new ResourceNotFoundException("Version does not belong to resume");
        }
        resume.setContentJson(new LinkedHashMap<>(version.getContentJson()));
        saveVersion(resume, "Restored v" + version.getVersionNumber());
        return ResumeMapper.toDetail(resumeRepository.save(resume));
    }

    private Resume findResume(Long id) {
        return resumeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found: " + id));
    }
}
