package com.fabhr.compliancechecker.service;
import com.fabhr.compliancechecker.dto.ComplianceResponseDTO;
import com.fabhr.compliancechecker.dto.SectionScoreDTO;
import com.fabhr.compliancechecker.entity.HrComplianceAudit;
import com.fabhr.compliancechecker.entity.HrComplianceReport;
import com.fabhr.compliancechecker.entity.HrComplianceSectionScore;
import com.fabhr.compliancechecker.repository.HrComplianceReportRepository;
import com.fabhr.compliancechecker.repository.HrComplianceRepository;
import com.fabhr.compliancechecker.repository.HrComplianceSectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HrCompilanceService {

    private final HrComplianceReportRepository reportRepository;
    private final HrComplianceSectionRepository sectionRepository;
    private final HrComplianceRepository auditRepository;

    public ComplianceResponseDTO generateComplianceReport(HrComplianceAudit audit) {

        HrComplianceAudit savedAudit = auditRepository.save(audit);
        ComplianceResponseDTO response = new ComplianceResponseDTO();

        List<String> warnings = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        List<SectionScoreDTO> sections = new ArrayList<>();

        int totalQuestions = 13;
        int yesCount = 0;

        // Helper
        yesCount += check(audit.getPfRegistered(), warnings,
                "PF Registration Missing");

        yesCount += check(audit.getPfDepositedOnTime(), warnings,
                "PF Contribution Delay");

        yesCount += check(audit.getEsicRegistered(), warnings,
                "ESIC Registration Missing");

        yesCount += check(audit.getEsicDepositedOnTime(), warnings,
                "ESIC Contribution Delay");

        yesCount += check(audit.getSalaryDisbursedOnTime(), warnings,
                "Salary Not Disbursed On Time");

        yesCount += check(audit.getMinimumWagesPaid(), warnings,
                "Minimum Wage Compliance Issue");

        yesCount += check(audit.getTdsDeducted(), warnings,
                "TDS Deduction Issue");

        yesCount += check(audit.getTdsReturnsFiled(), warnings,
                "TDS Return Filing Delay");

        yesCount += check(audit.getAppointmentLettersMaintained(), missing,
                "Appointment Letters Missing");

        yesCount += check(audit.getEmployeeRegisterMaintained(), missing,
                "Employee Register Missing");

        yesCount += check(audit.getPoshPolicy(), warnings,
                "POSH Policy Missing");

        yesCount += check(audit.getLeavePoliciesDefined(), missing,
                "Leave Policies Not Defined");

        yesCount += check(audit.getFnfProcessDefined(), missing,
                "Full & Final Process Missing");

        // Score
        double percentage = ((double) yesCount / totalQuestions) * 100;

        response.setOverallCompliancePercentage(percentage);
        response.setOverallScore((int) percentage);

        response.setCriticalWarnings(warnings);
        response.setMissingItems(missing);

        response.setSectionsAudited(6);

        // Section Scores
        sections.add(new SectionScoreDTO(
                "PF Compliance",
                calculateSection(audit.getPfRegistered(),
                        audit.getPfDepositedOnTime()),
                "MEDIUM"
        ));

        sections.add(new SectionScoreDTO(
                "ESIC Compliance",
                calculateSection(audit.getEsicRegistered(),
                        audit.getEsicDepositedOnTime()),
                "MEDIUM"
        ));

        sections.add(new SectionScoreDTO(
                "Payroll & Salary",
                calculateSection(audit.getSalaryDisbursedOnTime(),
                        audit.getMinimumWagesPaid()),
                "HIGH"
        ));

        sections.add(new SectionScoreDTO(
                "Income Tax / TDS",
                calculateSection(audit.getTdsDeducted(),
                        audit.getTdsReturnsFiled()),
                "HIGH"
        ));

        sections.add(new SectionScoreDTO(
                "Employee Records",
                calculateSection(audit.getAppointmentLettersMaintained(),
                        audit.getEmployeeRegisterMaintained()),
                "HIGH"
        ));

        sections.add(new SectionScoreDTO(
                "Workplace & HR Policies",
                calculateSection(audit.getPoshPolicy(),
                        audit.getLeavePoliciesDefined()),
                "HIGH"
        ));

        response.setSectionWiseScores(sections);

        // SAVE REPORT
        HrComplianceReport report = new HrComplianceReport();

        report.setAudit(savedAudit);
        report.setOverallScore((int) percentage);
        report.setOverallCompliancePercentage(percentage);
        report.setRiskLevel(getRiskLevel(percentage));
        report.setSectionsAudited(6);

        report.setCriticalWarnings(String.join(", ", warnings));
        report.setMissingItems(String.join(", ", missing));

        HrComplianceReport savedReport =
                reportRepository.save(report);

        // SAVE SECTION SCORES
        for (SectionScoreDTO dto : sections) {

            HrComplianceSectionScore section =
                    new HrComplianceSectionScore();

            section.setSectionName(dto.getSectionName());
            section.setPercentage(dto.getPercentage());
            section.setRiskLevel(dto.getRiskLevel());

            section.setReport(savedReport);

            sectionRepository.save(section);
        }

        return response;
    }

    private int check(String value, List<String> list, String message) {

        if ("yes".equalsIgnoreCase(value)) {
            return 1;
        }

        if ("no".equalsIgnoreCase(value)) {
            list.add(message);
        }

        return 0;
    }

    private double calculateSection(String a, String b) {

        int score = 0;

        if ("yes".equalsIgnoreCase(a)) score++;
        if ("yes".equalsIgnoreCase(b)) score++;

        return (score / 2.0) * 100;
    }

    private String getRiskLevel(double percentage) {

        if (percentage >= 75) {
            return "LOW";
        }

        if (percentage >= 40) {
            return "MEDIUM";
        }

        return "HIGH";
    }

    public ComplianceResponseDTO getReport(Long reportId) {

        HrComplianceReport report =
                reportRepository.findById(reportId)
                        .orElseThrow(() ->
                                new RuntimeException("Report Not Found"));

        List<HrComplianceSectionScore> sectionEntities =
                sectionRepository.findByReportId(reportId);

        List<SectionScoreDTO> sections = new ArrayList<>();

        for (HrComplianceSectionScore s : sectionEntities) {

            sections.add(new SectionScoreDTO(
                    s.getSectionName(),
                    s.getPercentage(),
                    s.getRiskLevel()
            ));
        }

        ComplianceResponseDTO response =
                new ComplianceResponseDTO();

        response.setOverallScore(report.getOverallScore());

        response.setOverallCompliancePercentage(
                report.getOverallCompliancePercentage());

        response.setSectionsAudited(
                report.getSectionsAudited());

        response.setCriticalWarnings(
                List.of(report.getCriticalWarnings().split(",")));

        response.setMissingItems(
                List.of(report.getMissingItems().split(",")));

        response.setSectionWiseScores(sections);

        return response;
    }
}
