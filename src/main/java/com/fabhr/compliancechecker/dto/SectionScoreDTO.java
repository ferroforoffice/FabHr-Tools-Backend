package com.fabhr.compliancechecker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SectionScoreDTO {

    private String sectionName;
    private Double percentage;
    private String riskLevel;
}