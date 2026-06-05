package com.fabhr.resumebuilder.service;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SampleResumeDataService {

    public Map<String, Object> buildSampleContent() {
        Map<String, Object> content = new LinkedHashMap<>();
        content.put("personalInfo", Map.of(
                "fullName", "John Doe",
                "jobTitle", "Senior Software Engineer",
                "email", "john.doe@email.com",
                "phone", "+1 (555) 123-4567",
                "location", "San Francisco, CA",
                "linkedin", "linkedin.com/in/johndoe",
                "website", "johndoe.dev"
        ));
        content.put("summary",
                "Results-driven software engineer with 8+ years building scalable web applications. "
                        + "Expert in TypeScript, Java, and cloud-native architectures. Passionate about clean code, "
                        + "mentoring teams, and delivering measurable business impact.");
        content.put("experience", List.of(
                Map.of(
                        "id", UUID.randomUUID().toString(),
                        "company", "TechNova Inc.",
                        "role", "Senior Software Engineer",
                        "location", "San Francisco, CA",
                        "startDate", "2021-03",
                        "endDate", "",
                        "current", true,
                        "description", "Led migration of monolith to microservices, reducing deployment time by 60%. "
                                + "Mentored 4 engineers and owned CI/CD pipeline improvements."
                ),
                Map.of(
                        "id", UUID.randomUUID().toString(),
                        "company", "CloudStack Labs",
                        "role", "Software Engineer",
                        "location", "Remote",
                        "startDate", "2018-06",
                        "endDate", "2021-02",
                        "current", false,
                        "description", "Built REST APIs serving 2M+ daily requests. Implemented observability with "
                                + "Prometheus and Grafana, cutting incident MTTR by 35%."
                )
        ));
        content.put("education", List.of(
                Map.of(
                        "id", UUID.randomUUID().toString(),
                        "institution", "University of California, Berkeley",
                        "degree", "B.S. Computer Science",
                        "location", "Berkeley, CA",
                        "startDate", "2014",
                        "endDate", "2018",
                        "gpa", "3.7"
                )
        ));
        content.put("skills", List.of(
                "TypeScript", "Angular", "Java", "Spring Boot", "PostgreSQL",
                "AWS", "Docker", "Kubernetes", "CI/CD", "System Design"
        ));
        content.put("projects", List.of(
                Map.of(
                        "id", UUID.randomUUID().toString(),
                        "name", "OpenResume API",
                        "url", "github.com/johndoe/openresume",
                        "description", "Open-source resume builder API with ATS scoring and PDF export.",
                        "technologies", "Java, Spring Boot, PostgreSQL"
                )
        ));
        content.put("certifications", List.of(
                Map.of(
                        "id", UUID.randomUUID().toString(),
                        "name", "AWS Solutions Architect – Associate",
                        "issuer", "Amazon Web Services",
                        "date", "2023-09"
                )
        ));
        content.put("languages", List.of(
                Map.of("id", UUID.randomUUID().toString(), "name", "English", "level", "Native"),
                Map.of("id", UUID.randomUUID().toString(), "name", "Spanish", "level", "Professional")
        ));
        content.put("achievements", List.of(
                Map.of(
                        "id", UUID.randomUUID().toString(),
                        "title", "Engineering Excellence Award",
                        "date", "2024",
                        "description", "Recognized for leading platform reliability initiative."
                )
        ));
        content.put("customSections", List.of());
        return content;
    }
}
