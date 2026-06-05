package com.fabhr.resumebuilder.controller;

import com.fabhr.resumebuilder.dto.*;
import com.fabhr.resumebuilder.mapper.ResumeMapper;
import com.fabhr.resumebuilder.service.ResumeImportService;
import com.fabhr.resumebuilder.service.ResumeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;
    private final ResumeImportService resumeImportService;

    @GetMapping
    public List<ResumeSummaryDto> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "updated") String sort) {
        return resumeService.list(search, status, sort);
    }

    @GetMapping("/{id}")
    public ResumeDetailDto get(@PathVariable Long id) {
        return resumeService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResumeDetailDto create(@Valid @RequestBody CreateResumeRequest request) {
        return resumeService.create(request);
    }

    @PostMapping(value = "/import", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ResumeDetailDto importFromText(@Valid @RequestBody ImportResumeTextRequest request) {
        return resumeImportService.createFromText(request);
    }

    @PostMapping(value = "/import/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ResumeDetailDto importFromFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "layoutKey", required = false) String layoutKey,
            @RequestParam(value = "title", required = false) String title) throws Exception {
        return resumeImportService.createFromFile(file, layoutKey, title);
    }

    @PostMapping(value = "/{id}/import", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResumeDetailDto importIntoResume(
            @PathVariable Long id,
            @Valid @RequestBody ImportResumeTextRequest request) {
        return resumeImportService.importIntoResume(id, request.text(), "Pasted resume");
    }

    @PostMapping(value = "/{id}/import/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResumeDetailDto importFileIntoResume(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) throws Exception {
        return resumeImportService.importFileIntoResume(id, file);
    }

    @PutMapping("/{id}")
    public ResumeDetailDto update(@PathVariable Long id, @Valid @RequestBody UpdateResumeRequest request) {
        return resumeService.update(id, request);
    }

    @PatchMapping("/{id}/autosave")
    public ResumeDetailDto autosave(@PathVariable Long id, @RequestBody UpdateResumeRequest request) {
        return resumeService.autosave(id, request);
    }

    @PatchMapping("/{id}/rename")
    public ResumeDetailDto rename(@PathVariable Long id, @Valid @RequestBody RenameResumeRequest request) {
        return resumeService.rename(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        resumeService.delete(id);
    }

    @PostMapping("/{id}/duplicate")
    public ResumeDetailDto duplicate(@PathVariable Long id) {
        return resumeService.duplicate(id);
    }

    @PostMapping("/{id}/public-link")
    public Map<String, String> publicLink(@PathVariable Long id) {
        String slug = resumeService.enablePublicLink(id);
        return Map.of("slug", slug, "url", "/public/resume/" + slug);
    }

    @GetMapping("/{id}/versions")
    public List<ResumeVersionDto> versions(@PathVariable Long id) {
        return resumeService.listVersions(id);
    }

    @PostMapping("/{id}/versions")
    public ResumeVersionDto saveVersion(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String label = body != null ? body.get("label") : null;
        return resumeService.saveVersion(id, label);
    }

    @PostMapping("/{id}/versions/{versionId}/restore")
    public ResumeDetailDto restore(@PathVariable Long id, @PathVariable Long versionId) {
        return resumeService.restoreVersion(id, versionId);
    }
}
