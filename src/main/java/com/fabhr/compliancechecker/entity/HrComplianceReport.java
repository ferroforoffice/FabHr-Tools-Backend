package com.fabhr.compliancechecker.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "hr_compliance_report")
@Data
public class HrComplianceReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer overallScore;

    private Double overallCompliancePercentage;

    private String riskLevel;

    private Integer sectionsAudited;

    @Column(columnDefinition = "TEXT")
    private String criticalWarnings;

    @Column(columnDefinition = "TEXT")
    private String missingItems;

    @OneToOne
    @JoinColumn(name = "audit_id")
    private HrComplianceAudit audit;
}
