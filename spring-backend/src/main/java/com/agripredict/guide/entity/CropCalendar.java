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
 * One calendar activity of a guide, mapped to {@code crop_calendars} (V18).
 * {@code regionId} is optional: null means the activity applies generally
 * rather than to a specific region.
 */
@Data
@Entity
@Table(name = "crop_calendars")
@NoArgsConstructor()
public class CropCalendar {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "crop_guide_id", nullable = false)
    private UUID cropGuideId;

    @Column(name = "region_id")
    private UUID regionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "season", nullable = false, length = 20)
    private GuideSeason season;

    @Column(name = "activity_name", nullable = false, length = 150)
    private String activityName;

    @Column(name = "activity_name_mm", length = 150)
    private String activityNameMm;

    @Column(name = "start_month", nullable = false)
    private Integer startMonth;

    @Column(name = "end_month", nullable = false)
    private Integer endMonth;

    @Column(name = "description", nullable = false, columnDefinition = "text")
    private String description;

    @Column(name = "description_mm", columnDefinition = "text")
    private String descriptionMm;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
