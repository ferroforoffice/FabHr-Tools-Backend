package com.fabhr.offerletter.dto;

import java.util.List;

public record OfferLetterResponse(
        String htmlContent,
        OfferLetterDocumentDto document,
        List<String> missingFields,
        List<String> warnings
) {}
