package com.fabhr.resumebuilder.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Map;

public record AIActionRequest(
        @NotBlank String action,
        String targetSection,
        String text,
        Map<String, Object> context
) {}
