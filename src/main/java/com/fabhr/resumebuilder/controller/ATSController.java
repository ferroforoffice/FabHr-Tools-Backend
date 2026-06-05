package com.fabhr.resumebuilder.controller;

import com.fabhr.resumebuilder.dto.ATSAnalysisDto;
import com.fabhr.resumebuilder.mapper.ResumeMapper;
import com.fabhr.resumebuilder.service.ATSService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/resumes/{resumeId}/ats")
@RequiredArgsConstructor
public class ATSController {

    private final ATSService atsService;

    @PostMapping("/analyze")
    public ATSAnalysisDto analyze(
            @PathVariable Long resumeId,
            @RequestBody Map<String, Long> body) {
        Long jdId = body.get("jobDescriptionId");
        return atsService.analyze(resumeId, jdId);
    }

    @GetMapping("/latest")
    public ATSAnalysisDto latest(@PathVariable Long resumeId) {
        return atsService.latest(resumeId);
    }

    @PostMapping("/optimize")
    public Map<String, Object> optimize(
            @PathVariable Long resumeId,
            @RequestBody Map<String, Long> body) {
        var resume = atsService.optimizeForJd(resumeId, body.get("jobDescriptionId"));
        return Map.of(
                "message", "Resume optimized for job description with Gemini AI",
                "resume", ResumeMapper.toDetail(resume)
        );
    }
}
