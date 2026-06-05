package com.fabhr.resumebuilder.controller;

import com.fabhr.resumebuilder.dto.AIActionRequest;
import com.fabhr.resumebuilder.dto.AIActionResponse;
import com.fabhr.resumebuilder.service.AIService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AIController {

    private final AIService aiService;

    @PostMapping("/action")
    public AIActionResponse action(@Valid @RequestBody AIActionRequest request) {
        return aiService.execute(request);
    }
}
