package com.agripredict.guide.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Source reference of a guide, mapped to {@code guide_sources} (V18).
 * Sources are attached to a guide (required for display) and may be linked
 * from pest/fertilizer rows via {@code sourceReferenceId}.
 */
@Data
@Entity
@Table(name = "guide_sources")
@NoArgsConstructor()
public class GuideSource {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "crop_guide_id", nullable = false)
    private UUID cropGuideId;

    @Column(name = "organization_name", nullable = false, length = 200)
    private String organizationName;

    @Column(name = "document_title", nullable = false, length = 300)
    private String documentTitle;

    @Column(name = "source_url", length = 500)
    private String sourceUrl;

    @Column(name = "publication_year")
    private Integer publicationYear;

    @Column(name = "reference_notes", columnDefinition = "text")
    private String referenceNotes;

    @Enumerated(EnumType.STRING)
    @Column(name = "language", nullable = false, length = 20)
    private GuideLanguage language;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
