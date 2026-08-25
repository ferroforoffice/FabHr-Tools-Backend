package com.fabhr.compliancechecker.dto;


import lombok.Data;
import java.util.List;

@Data
public class ComplianceResponseDTO {

    private Integer overallScore;
    private Double overallCompliancePercentage;

    private List<String> criticalWarnings;
    private List<String> missingItems;

    private Integer sectionsAudited;

    private List<SectionScoreDTO> sectionWiseScores;
}
