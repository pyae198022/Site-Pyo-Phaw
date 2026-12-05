package com.agripredict.farmer.repository;

import com.agripredict.farmer.entity.Farm;
import com.agripredict.farmer.entity.FarmStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FarmRepository extends JpaRepository<Farm, UUID> {

    List<Farm> findByFarmerId(UUID farmerProfileId);

    @EntityGraph(attributePaths = {"township", "township.region"})
    List<Farm> findByFarmerIdAndStatusOrderByCreatedAtDesc(
            UUID farmerProfileId, FarmStatus status);

    @EntityGraph(attributePaths = {"township", "township.region"})
    Optional<Farm> findByIdAndFarmerId(UUID id, UUID farmerProfileId);

    boolean existsByIdAndFarmerId(UUID id, UUID farmerProfileId);
}
