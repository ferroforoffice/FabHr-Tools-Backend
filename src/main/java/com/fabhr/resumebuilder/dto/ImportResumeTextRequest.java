package com.fabhr.resumebuilder.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ImportResumeTextRequest(
        @NotBlank @Size(min = 80, max = 200_000) String text,
        @Size(max = 200) String title,
        String layoutKey
) {}
