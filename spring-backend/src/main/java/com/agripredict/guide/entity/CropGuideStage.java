package com.agripredict.guide.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
 * One cultivation step of a guide, mapped to {@code crop_guide_stages} (V18).
 * Stages are ordered per guide by {@code stageNumber} (unique per guide).
 */
@Data
@Entity
@Table(name = "crop_guide_stages")
@NoArgsConstructor()
public class CropGuideStage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "crop_guide_id", nullable = false)
    private UUID cropGuideId;

    @Column(name = "stage_number", nullable = false)
    private Integer stageNumber;

    @Column(name = "stage_name", nullable = false, length = 150)
    private String stageName;

    @Column(name = "stage_name_mm", length = 150)
    private String stageNameMm;

    @Column(name = "description", nullable = false, columnDefinition = "text")
    private String description;

    @Column(name = "description_mm", columnDefinition = "text")
    private String descriptionMm;

    @Column(name = "recommended_duration_days")
    private Integer recommendedDurationDays;

    @Column(name = "recommended_actions", nullable = false, columnDefinition = "text")
    private String recommendedActions;

    @Column(name = "recommended_actions_mm", columnDefinition = "text")
    private String recommendedActionsMm;

    @Column(name = "warning_notes", columnDefinition = "text")
    private String warningNotes;

    @Column(name = "warning_notes_mm", columnDefinition = "text")
    private String warningNotesMm;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
