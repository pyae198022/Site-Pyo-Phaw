package com.agripredict.location.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Data
@Entity
@Table(
        name = "townships",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_townships_region_id_name",
                        columnNames = {"region_id", "name"}),
                @UniqueConstraint(
                        name = "uq_townships_source_pcode",
                        columnNames = {"source_pcode"})
        })
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(exclude = "region")
@EqualsAndHashCode(exclude = "region")
public class Township {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "region_id", nullable = false)
    private Region region;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "name_mm", nullable = false, length = 150)
    private String nameMm;

    @Column(name = "source_pcode", nullable = false, length = 20)
    private String sourcePcode;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TownshipStatus status = TownshipStatus.ACTIVE;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Township(Region region, String name, String nameMm, String sourcePcode) {
        this.region = region;
        this.name = name;
        this.nameMm = nameMm;
        this.sourcePcode = sourcePcode;
    }
}
