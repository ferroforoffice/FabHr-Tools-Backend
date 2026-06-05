package com.fabhr.resumebuilder.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateResumeRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank String layoutKey,
        boolean useSampleData
) {}
