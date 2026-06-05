package com.fabhr.resumebuilder.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "resume_templates", indexes = {
        @Index(name = "idx_template_category", columnList = "category"),
        @Index(name = "idx_template_layout_key", columnList = "layout_key", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private TemplateCategory category;

    @Column(name = "layout_key", nullable = false, unique = true, length = 64)
    private String layoutKey;

    @Column(name = "thumbnail_url", length = 512)
    private String thumbnailUrl;

    @Column(name = "ats_friendliness", nullable = false)
    private int atsFriendliness;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;
}
