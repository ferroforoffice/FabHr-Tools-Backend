package com.fabhr.resumebuilder.controller;

import com.fabhr.resumebuilder.dto.ImportJobDescriptionUrlRequest;
import com.fabhr.resumebuilder.dto.JobDescriptionDto;
import com.fabhr.resumebuilder.dto.UploadJobDescriptionRequest;
import com.fabhr.resumebuilder.service.JobDescriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resumes/{resumeId}/job-descriptions")
@RequiredArgsConstructor
public class JobDescriptionController {

    private final JobDescriptionService jobDescriptionService;

    @GetMapping
    public List<JobDescriptionDto> list(@PathVariable Long resumeId) {
        return jobDescriptionService.listForResume(resumeId);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public JobDescriptionDto uploadText(
            @PathVariable Long resumeId,
            @Valid @RequestBody UploadJobDescriptionRequest request) {
        return jobDescriptionService.upload(resumeId, request);
    }

    @PostMapping(value = "/from-url", consumes = MediaType.APPLICATION_JSON_VALUE)
    public JobDescriptionDto uploadFromUrl(
            @PathVariable Long resumeId,
            @Valid @RequestBody ImportJobDescriptionUrlRequest request) {
        return jobDescriptionService.uploadFromUrl(resumeId, request.url());
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public JobDescriptionDto uploadFile(
            @PathVariable Long resumeId,
            @RequestParam("file") MultipartFile file) throws Exception {
        String text = jobDescriptionService.extractPlainText(file.getBytes(), file.getContentType());
        return jobDescriptionService.upload(resumeId, new UploadJobDescriptionRequest(
                text,
                file.getOriginalFilename(),
                file.getContentType()
        ));
    }

    @PostMapping("/extract-keywords")
    public Map<String, List<String>> extractKeywords(@RequestBody Map<String, String> body) {
        String text = body.getOrDefault("text", "");
        return Map.of("keywords", jobDescriptionService.extractKeywords(text));
    }
}
