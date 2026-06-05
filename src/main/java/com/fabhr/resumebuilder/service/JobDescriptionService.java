package com.fabhr.resumebuilder.service;

import com.fabhr.resumebuilder.dto.JobDescriptionDto;
import com.fabhr.resumebuilder.dto.UploadJobDescriptionRequest;
import com.fabhr.resumebuilder.entity.JobDescription;
import com.fabhr.resumebuilder.entity.Resume;
import com.fabhr.resumebuilder.exception.ResourceNotFoundException;
import com.fabhr.resumebuilder.mapper.ResumeMapper;
import com.fabhr.resumebuilder.repository.JobDescriptionRepository;
import com.fabhr.resumebuilder.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobDescriptionService {

    private static final Pattern WORD = Pattern.compile("[a-zA-Z][a-zA-Z+#.]{1,}");

    private final JobDescriptionRepository jobDescriptionRepository;
    private final ResumeRepository resumeRepository;
    private final JobDescriptionUrlFetcher urlFetcher;

    @Transactional
    public JobDescriptionDto upload(Long resumeId, UploadJobDescriptionRequest request) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found: " + resumeId));
        List<String> keywords = extractKeywords(request.text());
        JobDescription jd = JobDescription.builder()
                .resume(resume)
                .fileName(request.fileName())
                .mimeType(request.mimeType())
                .rawText(request.text())
                .extractedKeywords(keywords)
                .build();
        return ResumeMapper.toJobDescription(jobDescriptionRepository.save(jd));
    }

    @Transactional
    public JobDescriptionDto uploadFromUrl(Long resumeId, String url) {
        String text = urlFetcher.fetchAsPlainText(url);
        return upload(resumeId, new UploadJobDescriptionRequest(
                text,
                urlFetcher.displayNameForUrl(url),
                "text/html"
        ));
    }

    @Transactional(readOnly = true)
    public List<JobDescriptionDto> listForResume(Long resumeId) {
        return jobDescriptionRepository.findByResumeIdOrderByCreatedAtDesc(resumeId).stream()
                .map(ResumeMapper::toJobDescription)
                .toList();
    }

    public List<String> extractKeywords(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        Set<String> stop = Set.of("the", "and", "for", "with", "this", "that", "will", "your", "our", "are", "you");
        Map<String, Long> freq = Arrays.stream(text.toLowerCase().split("\\s+"))
                .map(w -> w.replaceAll("[^a-z+#.]", ""))
                .filter(w -> w.length() > 2 && !stop.contains(w))
                .collect(Collectors.groupingBy(w -> w, Collectors.counting()));
        return freq.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(25)
                .map(Map.Entry::getKey)
                .toList();
    }

    public String extractPlainText(byte[] bytes, String mimeType) {
        String raw = new String(bytes);
        return raw.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]", " ").trim();
    }
}
