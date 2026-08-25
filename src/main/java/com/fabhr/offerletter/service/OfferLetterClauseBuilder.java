package com.fabhr.offerletter.service;

import com.fabhr.offerletter.dto.GenerateOfferLetterRequest;

import java.util.Locale;

final class OfferLetterClauseBuilder {

    private OfferLetterClauseBuilder() {}

    static String probationClause(GenerateOfferLetterRequest req) {
        if (!Boolean.TRUE.equals(req.includeProbationClause())) {
            return "";
        }
        String period = OfferLetterFormatter.blankToEmpty(req.probationPeriod());
        String duration = period.isEmpty() ? "the standard probation period defined in company policy" : period;
        return paragraph(
                "Probation",
                "Your employment will be subject to a probationary period of "
                        + escape(duration)
                        + ". During this time, either party may end the engagement with notice as per policy. "
                        + "Confirmation is subject to satisfactory performance and conduct reviews."
        );
    }

    static String ndaClause(GenerateOfferLetterRequest req) {
        if (!Boolean.TRUE.equals(req.includeNdaClause())) {
            return "";
        }
        return paragraph(
                "Non-disclosure",
                "You agree not to disclose, reproduce, or misuse confidential information belonging to "
                        + escape(OfferLetterFormatter.blankToEmpty(req.companyName()))
                        + ", its clients, or partners, during and after your association, except where disclosure is required by law."
        );
    }

    static String confidentialityClause(GenerateOfferLetterRequest req) {
        if (!Boolean.TRUE.equals(req.includeConfidentialityClause())) {
            return "";
        }
        return paragraph(
                "Confidentiality",
                "You shall protect proprietary data, trade secrets, customer information, and internal communications. "
                        + "Unauthorized sharing or use of such information may result in disciplinary action, including termination."
        );
    }

    static String terminationClause(GenerateOfferLetterRequest req) {
        if (!Boolean.TRUE.equals(req.includeTerminationClause())) {
            return "";
        }
        String notice = OfferLetterFormatter.blankToEmpty(req.noticePeriod());
        String noticeText = notice.isEmpty() ? "applicable notice periods under company policy" : notice;
        return paragraph(
                "Termination",
                "Either party may terminate this engagement by providing "
                        + escape(noticeText)
                        + " written notice, or immediately for cause as defined under applicable law and company policy."
        );
    }

    static String remoteClause(GenerateOfferLetterRequest req) {
        if (!Boolean.TRUE.equals(req.includeRemoteClause())) {
            return "";
        }
        String mode = OfferLetterFormatter.blankToEmpty(req.workMode());
        String modeText = mode.isEmpty() ? "remote or hybrid" : mode.toLowerCase(Locale.ROOT);
        return paragraph(
                "Remote / hybrid work",
                "Where work is performed in a "
                        + escape(modeText)
                        + " arrangement, you are expected to maintain productivity, availability during agreed hours, "
                        + "and compliance with information-security requirements for off-site work."
        );
    }

    private static String paragraph(String title, String body) {
        return "<p><strong>" + escape(title) + ".</strong> " + body + "</p>";
    }

    private static String escape(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
