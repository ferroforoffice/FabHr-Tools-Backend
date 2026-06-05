package com.fabhr.resumebuilder.controller;

import com.fabhr.resumebuilder.dto.ResumeDetailDto;
import com.fabhr.resumebuilder.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/resumes")
@RequiredArgsConstructor
public class PublicResumeController {

    private final ResumeService resumeService;

    @GetMapping("/{slug}")
    public ResumeDetailDto getBySlug(@PathVariable String slug) {
        return resumeService.getBySlug(slug);
    }
}
