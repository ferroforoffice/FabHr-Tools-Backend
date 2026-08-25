package com.fabhr.offerletter.service;

import com.fabhr.offerletter.dto.GenerateOfferLetterRequest;
import com.fabhr.offerletter.dto.OfferLetterDocumentDto;
import com.fabhr.offerletter.dto.OfferLetterResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class OfferLetterService {

    public OfferLetterResponse generate(GenerateOfferLetterRequest req) {
        List<String> missing = validate(req);
        List<String> warnings = collectWarnings(req);

        if (!missing.isEmpty()) {
            return new OfferLetterResponse(null, null, missing, warnings);
        }

        String letterKind = normalizeLetterKind(req.type());
        OfferLetterDocumentDto document = buildDocument(req, letterKind);
        return new OfferLetterResponse(null, document, List.of(), warnings);
    }

    private List<String> validate(GenerateOfferLetterRequest req) {
        List<String> missing = new ArrayList<>();
        require(missing, "Company name", req.companyName());
        require(missing, "Candidate name", req.candidateName());
        require(missing, "Designation", req.designation());
        require(missing, "Offer date", req.offerDate());
        require(missing, "Joining date", req.joiningDate());
        require(missing, "Location", req.location());

        String kind = normalizeLetterKind(req.type());
        if ("INTERN".equals(kind)) {
            if (req.monthlyGross() == null && req.annualCtc() == null) {
                missing.add("Stipend (monthly gross or annual CTC)");
            }
        } else if (req.annualCtc() == null && req.monthlyGross() == null) {
            missing.add("Annual CTC or monthly gross");
        }

        return missing;
    }

    private List<String> collectWarnings(GenerateOfferLetterRequest req) {
        List<String> warnings = new ArrayList<>();
        if (OfferLetterFormatter.isBlank(req.hrName())) {
            warnings.add("HR signatory name is empty — the letter will show a placeholder.");
        }
        if (OfferLetterFormatter.isBlank(req.reportingManager())) {
            warnings.add("Reporting manager is empty.");
        }
        if (OfferLetterFormatter.isBlank(req.candidateEmail())) {
            warnings.add("Candidate email is empty.");
        }
        String logo = OfferLetterFormatter.blankToEmpty(req.companyLogoDataUrl());
        if (!logo.isEmpty() && logo.length() > 500_000) {
            warnings.add("Company logo is very large; preview rendering may be slow.");
        }
        return warnings;
    }

    private OfferLetterDocumentDto buildDocument(GenerateOfferLetterRequest req, String letterKind) {
        String probationPeriod = OfferLetterFormatter.blankToEmpty(req.probationPeriod());
        String noticePeriod = OfferLetterFormatter.blankToEmpty(req.noticePeriod());
        String internshipDuration = "INTERN".equals(letterKind) ? probationPeriod : "";
        String contractPeriod = "CONTRACT".equals(letterKind)
                ? firstNonBlank(probationPeriod, noticePeriod, "As per agreement")
                : "";

        Double stipendSource = req.monthlyGross() != null ? req.monthlyGross() : req.annualCtc();

        return new OfferLetterDocumentDto(
                letterKind,
                buildLogoHtml(req.companyLogoDataUrl()),
                OfferLetterFormatter.blankToEmpty(req.companyName()),
                OfferLetterFormatter.blankToEmpty(req.companyAddress()),
                OfferLetterFormatter.blankToEmpty(req.companyEmail()),
                OfferLetterFormatter.blankToEmpty(req.companyPhone()),
                OfferLetterFormatter.blankToEmpty(req.hrName()),
                OfferLetterFormatter.blankToEmpty(req.hrDesignation()),
                OfferLetterFormatter.blankToEmpty(req.candidateName()),
                OfferLetterFormatter.blankToEmpty(req.candidateAddress()),
                OfferLetterFormatter.blankToEmpty(req.candidateEmail()),
                OfferLetterFormatter.blankToEmpty(req.candidatePhone()),
                OfferLetterFormatter.blankToEmpty(req.designation()),
                OfferLetterFormatter.blankToEmpty(req.department()),
                OfferLetterFormatter.blankToEmpty(req.offerDate()),
                OfferLetterFormatter.blankToEmpty(req.joiningDate()),
                OfferLetterFormatter.blankToEmpty(req.location()),
                OfferLetterFormatter.blankToEmpty(req.reportingManager()),
                noticePeriod,
                OfferLetterFormatter.blankToEmpty(req.workMode()),
                probationPeriod,
                OfferLetterFormatter.formatMoney(req.annualCtc()),
                OfferLetterFormatter.formatMoney(req.monthlyGross()),
                OfferLetterFormatter.formatMoney(req.bonus()),
                OfferLetterFormatter.formatMoney(req.retentionBonus()),
                OfferLetterFormatter.blankToEmpty(req.benefits()),
                internshipDuration,
                OfferLetterFormatter.formatMoney(stipendSource),
                contractPeriod,
                OfferLetterClauseBuilder.probationClause(req),
                OfferLetterClauseBuilder.ndaClause(req),
                OfferLetterClauseBuilder.confidentialityClause(req),
                OfferLetterClauseBuilder.terminationClause(req),
                OfferLetterClauseBuilder.remoteClause(req)
        );
    }

    private static String buildLogoHtml(String dataUrl) {
        String logo = OfferLetterFormatter.blankToEmpty(dataUrl);
        if (logo.isEmpty()) {
            return "";
        }
        if (!logo.startsWith("data:image/")) {
            return "";
        }
        return "<div class=\"ol-logo\"><img src=\"" + escapeAttribute(logo) + "\" alt=\"Company logo\" /></div>";
    }

    private static String escapeAttribute(String value) {
        return value
                .replace("&", "&amp;")
                .replace("\"", "&quot;");
    }

    private static void require(List<String> missing, String label, String value) {
        if (OfferLetterFormatter.isBlank(value)) {
            missing.add(label);
        }
    }

    private static String normalizeLetterKind(String type) {
        if (type == null || type.isBlank()) {
            return "FULL_TIME";
        }
        return type.trim().toUpperCase(Locale.ROOT);
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (!OfferLetterFormatter.isBlank(value)) {
                return value.trim();
            }
        }
        return "";
    }
}
