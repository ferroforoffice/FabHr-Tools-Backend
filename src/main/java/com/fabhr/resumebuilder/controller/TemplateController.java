package com.fabhr.resumebuilder.controller;

import com.fabhr.resumebuilder.dto.TemplateDto;
import com.fabhr.resumebuilder.service.TemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/templates")
@RequiredArgsConstructor
public class TemplateController {

    private final TemplateService templateService;

    @GetMapping
    public List<TemplateDto> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search) {
        return templateService.list(category, search);
    }
}
