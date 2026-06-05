package com.fabhr.resumebuilder.service.ai;

public final class AiPrompts {

    private static final String RESUME_WRITER =
            "You are an expert resume writer. Use only facts from the user's text. "
                    + "Do not invent employers, dates, degrees, or metrics. "
                    + "Return only the rewritten text with no markdown fences or commentary.";

    private static final String JD_OPTIMIZER =
            "You are an expert resume optimizer for applicant tracking systems. "
                    + "Tailor wording to match the job description using keywords where truthful. "
                    + "Never invent employers, dates, degrees, certifications, or metrics. "
                    + "Preserve every id field unchanged. "
                    + "Return ONLY valid JSON matching the input resume schema.";

    private AiPrompts() {}

    public static String systemForAction(String action) {
        return switch (action) {
            case "improve-summary" -> RESUME_WRITER + " Improve the professional summary.";
            case "rewrite-experience" -> RESUME_WRITER + " Rewrite experience bullets: strong verbs, impact, concise.";
            case "make-ats-friendly" -> RESUME_WRITER + " Make text ATS-friendly: clear keywords, no special symbols.";
            case "professional-tone" -> RESUME_WRITER + " Use a formal professional tone.";
            case "quantify-achievements" -> RESUME_WRITER
                    + " Add realistic metrics only if implied by the text; otherwise keep factual.";
            case "shorten-content" -> RESUME_WRITER + " Shorten while keeping key achievements.";
            default -> RESUME_WRITER;
        };
    }

    public static String userForAction(String action, String text, String targetSection) {
        String section = targetSection != null && !targetSection.isBlank()
                ? "Section: " + targetSection + "\n"
                : "";
        return section + "Action: " + action + "\n\nText to rewrite:\n" + text;
    }

    public static String jdOptimizeSystem() {
        return JD_OPTIMIZER;
    }

    public static String jdOptimizeUser(String resumeJson, String jobDescription) {
        String jd = jobDescription.length() > 12_000
                ? jobDescription.substring(0, 12_000) + "\n...[truncated]"
                : jobDescription;
        return "Job description:\n" + jd + "\n\nResume JSON:\n" + resumeJson;
    }

    public static String resumeImportSystem() {
        return "You are an expert resume parser. Extract structured data from the user's resume text. "
                + "Use only information present in the text — do not invent employers, dates, degrees, or skills. "
                + "Generate a new UUID string for every id field in array items. "
                + "Return ONLY valid JSON with this exact top-level structure:\n"
                + "{\n"
                + "  \"personalInfo\": {\"fullName\",\"jobTitle\",\"email\",\"phone\",\"location\",\"linkedin\",\"website\"},\n"
                + "  \"summary\": string,\n"
                + "  \"experience\": [{\"id\",\"company\",\"role\",\"location\",\"startDate\",\"endDate\",\"current\",\"description\"}],\n"
                + "  \"education\": [{\"id\",\"institution\",\"degree\",\"location\",\"startDate\",\"endDate\",\"gpa\"}],\n"
                + "  \"skills\": [string],\n"
                + "  \"projects\": [{\"id\",\"name\",\"url\",\"description\",\"technologies\"}],\n"
                + "  \"certifications\": [{\"id\",\"name\",\"issuer\",\"date\"}],\n"
                + "  \"languages\": [{\"id\",\"name\",\"level\"}],\n"
                + "  \"achievements\": [{\"id\",\"title\",\"date\",\"description\"}],\n"
                + "  \"customSections\": [{\"id\",\"title\",\"content\"}]\n"
                + "}\n"
                + "Use ISO-like dates (YYYY-MM or YYYY) when possible. Set current=true only when the text indicates a present role.";
    }

    public static String resumeImportUser(String resumeText) {
        String text = resumeText.length() > 24_000
                ? resumeText.substring(0, 24_000) + "\n...[truncated]"
                : resumeText;
        return "Resume text to parse:\n\n" + text;
    }
}
