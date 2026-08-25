package com.fabhr.offerletter.controller;

import com.fabhr.offerletter.dto.GenerateOfferLetterRequest;
import com.fabhr.offerletter.dto.OfferLetterResponse;
import com.fabhr.offerletter.service.OfferLetterService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/offer-letter")
@RequiredArgsConstructor
public class OfferLetterController {

    private final OfferLetterService offerLetterService;

    @PostMapping("/generate")
    public OfferLetterResponse generate(@RequestBody GenerateOfferLetterRequest request) {
        return offerLetterService.generate(request);
    }
}
