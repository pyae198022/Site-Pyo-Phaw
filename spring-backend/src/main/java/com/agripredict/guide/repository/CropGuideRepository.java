package com.agripredict.guide.repository;

import com.agripredict.guide.entity.CropGuide;
import com.agripredict.guide.entity.GuideStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CropGuideRepository extends JpaRepository<CropGuide, UUID> {

    /**
     * Paged guide search used by the farmer-facing list endpoint.
     *
     * <p>Restricts to a single status (callers pass {@link GuideStatus#PUBLISHED}
     * for farmers). Joins {@code crops} so the pattern can match the crop
     * name as well as the guide title in either language. All filters are
     * optional; a null pattern matches everything. The caller pre-lowercases
     * and wraps the search term in {@code %} so the parameter is never passed
     * through a SQL function (avoids a PostgreSQL {@code lower(bytea)} binding
     * error on null parameters).</p>
     */
    @Query("""
            SELECT g FROM CropGuide g, Crop c
            WHERE c.id = g.cropId
              AND g.status = :status
              AND (:cropId IS NULL OR g.cropId = :cropId)
              AND (:season IS NULL OR g.season = :season)
              AND (:regionId IS NULL OR g.regionId = :regionId)
              AND (:pattern IS NULL
                   OR LOWER(g.title) LIKE :pattern
                   OR LOWER(g.titleMm) LIKE :pattern
                   OR LOWER(c.name) LIKE :pattern)
            """)
    Page<CropGuide> searchGuides(
            @Param("status") GuideStatus status,
            @Param("cropId") UUID cropId,
            @Param("season") com.agripredict.guide.entity.GuideSeason season,
            @Param("regionId") UUID regionId,
            @Param("pattern") String pattern,
            Pageable pageable);

    /**
     * Same as {@link #searchGuides} but restricted to a set of crop ids —
     * used to build the personalized "guides for my crops" section.
     *
     * <p>Unlike the single {@code cropId} filter, {@code cropIds} must never
     * be empty when this method is called (the service only routes here for
     * a non-empty list), because an {@code IN} parameter cannot be null.</p>
     */
    @Query("""
            SELECT g FROM CropGuide g, Crop c
            WHERE c.id = g.cropId
              AND g.status = :status
              AND g.cropId IN :cropIds
              AND (:season IS NULL OR g.season = :season)
              AND (:regionId IS NULL OR g.regionId = :regionId)
              AND (:pattern IS NULL
                   OR LOWER(g.title) LIKE :pattern
                   OR LOWER(g.titleMm) LIKE :pattern
                   OR LOWER(c.name) LIKE :pattern)
            """)
    Page<CropGuide> searchGuidesByCropIds(
            @Param("status") GuideStatus status,
            @Param("cropIds") java.util.List<UUID> cropIds,
            @Param("season") com.agripredict.guide.entity.GuideSeason season,
            @Param("regionId") UUID regionId,
            @Param("pattern") String pattern,
            Pageable pageable);

    long countByStatus(GuideStatus status);
}
