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
 * Pest or disease entry of a guide, mapped to {@code pest_disease_guides}
 * (V18). IPM-first content: prevention and treatment text is required;
 * pesticide guidance is optional and must never carry invented dosages.
 */
@Data
@Entity
@Table(name = "pest_disease_guides")
@NoArgsConstructor()
public class PestDiseaseGuide {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "crop_guide_id", nullable = false)
    private UUID cropGuideId;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "name_mm", length = 150)
    private String nameMm;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 10)
    private PestDiseaseType type;

    @Column(name = "symptoms", nullable = false, columnDefinition = "text")
    private String symptoms;

    @Column(name = "symptoms_mm", columnDefinition = "text")
    private String symptomsMm;

    @Column(name = "prevention_methods", nullable = false, columnDefinition = "text")
    private String preventionMethods;

    @Column(name = "prevention_methods_mm", columnDefinition = "text")
    private String preventionMethodsMm;

    @Column(name = "treatment_methods", nullable = false, columnDefinition = "text")
    private String treatmentMethods;

    @Column(name = "treatment_methods_mm", columnDefinition = "text")
    private String treatmentMethodsMm;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity_level", nullable = false, length = 10)
    private SeverityLevel severityLevel;

    @Column(name = "pesticide_guidance", columnDefinition = "text")
    private String pesticideGuidance;

    @Column(name = "pesticide_guidance_mm", columnDefinition = "text")
    private String pesticideGuidanceMm;

    @Column(name = "source_reference_id")
    private UUID sourceReferenceId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
