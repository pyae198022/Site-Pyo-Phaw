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
 * Fertilizer guidance entry of a guide, mapped to {@code fertilizer_guides}
 * (V18). Dosage text is optional and must defer to soil tests and local
 * official recommendations - never invented rates.
 */
@Data
@Entity
@Table(name = "fertilizer_guides")
@NoArgsConstructor()
public class FertilizerGuide {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "crop_guide_id", nullable = false)
    private UUID cropGuideId;

    @Column(name = "fertilizer_name", nullable = false, length = 150)
    private String fertilizerName;

    @Column(name = "fertilizer_name_mm", length = 150)
    private String fertilizerNameMm;

    @Enumerated(EnumType.STRING)
    @Column(name = "fertilizer_type", nullable = false, length = 20)
    private FertilizerType fertilizerType;

    @Column(name = "growth_stage", nullable = false, length = 150)
    private String growthStage;

    @Column(name = "growth_stage_mm", length = 150)
    private String growthStageMm;

    @Column(name = "application_method", nullable = false, columnDefinition = "text")
    private String applicationMethod;

    @Column(name = "application_method_mm", columnDefinition = "text")
    private String applicationMethodMm;

    @Column(name = "dosage_guidance", columnDefinition = "text")
    private String dosageGuidance;

    @Column(name = "dosage_guidance_mm", columnDefinition = "text")
    private String dosageGuidanceMm;

    @Column(name = "warning_notes", columnDefinition = "text")
    private String warningNotes;

    @Column(name = "warning_notes_mm", columnDefinition = "text")
    private String warningNotesMm;

    @Column(name = "source_reference_id")
    private UUID sourceReferenceId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
