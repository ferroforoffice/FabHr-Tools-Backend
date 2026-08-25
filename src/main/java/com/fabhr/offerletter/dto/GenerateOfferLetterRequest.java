package com.fabhr.offerletter.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GenerateOfferLetterRequest(
        String layoutId,
        String type,
        String offerDate,
        String companyName,
        String companyAddress,
        String hrName,
        String hrDesignation,
        String companyEmail,
        String companyPhone,
        String companyLogoDataUrl,
        String candidateName,
        String candidateAddress,
        String candidateEmail,
        String candidatePhone,
        String designation,
        String joiningDate,
        String location,
        String reportingManager,
        String department,
        String noticePeriod,
        String probationPeriod,
        String workMode,
        Double annualCtc,
        Double monthlyGross,
        Double bonus,
        Double retentionBonus,
        String benefits,
        Boolean includeProbationClause,
        Boolean includeNdaClause,
        Boolean includeConfidentialityClause,
        Boolean includeTerminationClause,
        Boolean includeRemoteClause
) {}
