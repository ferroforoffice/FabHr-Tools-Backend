package com.fabhr.resumebuilder.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ImportJobDescriptionUrlRequest(
        @NotBlank @Size(max = 2048) String url
) {}
