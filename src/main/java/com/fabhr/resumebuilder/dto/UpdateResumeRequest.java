package com.fabhr.resumebuilder.dto;

import com.fabhr.resumebuilder.entity.ResumeStatus;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Map;

public record UpdateResumeRequest(
        @Size(max = 200) String title,
        ResumeStatus status,
        Map<String, Object> contentJson,
        List<String> sectionOrder,
        Integer atsScore
) {}
