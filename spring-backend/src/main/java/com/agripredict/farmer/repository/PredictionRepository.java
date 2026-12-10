package com.agripredict.farmer.repository;

import com.agripredict.farmer.entity.Prediction;
import com.agripredict.farmer.enumeration.PredictionType;
import com.agripredict.farmer.enumeration.PredictionStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PredictionRepository extends JpaRepository<Prediction, UUID> {

    /**
     * Find predictions by farmer ID (scoped to authenticated farmer), paged.
     * The Prediction entity has no JPA associations, so no entity graph is needed.
     */
    Page<Prediction> findByFarmerId(UUID farmerId, Pageable pageable);

    /**
     * Find predictions by farmer ID (scoped to authenticated farmer).
     */
    List<Prediction> findByFarmerIdOrderByCreatedAtDesc(UUID farmerId);

    /**
     * Find a prediction by ID and farmer ID.
     * Ensures farmer-scoped access control.
     */
    Optional<Prediction> findByIdAndFarmerId(UUID id, UUID farmerId);

    /**
     * Find predictions by farm ID and farmer ID.
     * Ensures the farm belongs to the specified farmer.
     */
    List<Prediction> findByFarmIdAndFarmerId(UUID farmId, UUID farmerId);

    /**
     * Find prediction by idempotency key and farmer ID.
     * Enforces idempotency: unique (farmer_id, idempotency_key) constraint.
     */
    Optional<Prediction> findByFarmerIdAndIdempotencyKey(UUID farmerId, UUID idempotencyKey);

    /**
     * Find predictions by prediction type and farmer.
     */
    List<Prediction> findByFarmerIdAndPredictionTypeOrderByCreatedAtDesc(UUID farmerId, PredictionType type);

    /**
     * Find predictions by status and farmer.
     */
    List<Prediction> findByFarmerIdAndStatusOrderByCreatedAtDesc(UUID farmerId, PredictionStatus status);

    /**
     * Find predictions by farm ID (all farmers, for admin or farm-specific queries).
     */
    List<Prediction> findByFarmIdOrderByCreatedAtDesc(UUID farmId);

    /**
     * Count predictions by farmer ID.
     */
    long countByFarmerId(UUID farmerId);

    /**
     * Count predictions by status and farmer.
     */
    long countByFarmerIdAndStatus(UUID farmerId, PredictionStatus status);

    /**
     * Find predictions by prediction type.
     */
    List<Prediction> findByPredictionTypeOrderByCreatedAtDesc(PredictionType type);

    /**
     * Find predictions by status.
     */
    List<Prediction> findByStatusOrderByCreatedAtDesc(PredictionStatus status);
}
