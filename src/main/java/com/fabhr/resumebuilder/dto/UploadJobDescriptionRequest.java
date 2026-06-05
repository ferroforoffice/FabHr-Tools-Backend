package com.fabhr.resumebuilder.dto;

import jakarta.validation.constraints.NotBlank;

public record UploadJobDescriptionRequest(
        @NotBlank String text,
        String fileName,
        String mimeType
) {}
