package com.fabhr.resumebuilder.dto;

import com.fabhr.resumebuilder.entity.TemplateCategory;

public record TemplateDto(
        Long id,
        String name,
        TemplateCategory category,
        String layoutKey,
        String thumbnailUrl,
        int atsFriendliness,
        String description
) {}
