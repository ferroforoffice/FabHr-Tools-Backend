package com.fabhr.compliancechecker.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "hr_compliance_section_score")
@Data
public class HrComplianceSectionScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sectionName;

    private Double percentage;

    private String riskLevel;

    @ManyToOne
    @JoinColumn(name = "report_id")
    private HrComplianceReport report;
}
