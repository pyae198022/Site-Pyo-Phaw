package com.agripredict.location.repository;

import com.agripredict.location.entity.Region;
import com.agripredict.location.entity.RegionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Persistence access for {@link Region}. Business logic belongs in services.
 *
 * <p>{@code findById(UUID)} is inherited from {@link JpaRepository}. The
 * database's unique constraint on {@code regions.name} backs
 * {@link #findByNameIgnoreCase(String)}.</p>
 */
@Repository
public interface RegionRepository extends JpaRepository<Region, UUID> {

    List<Region> findByStatusOrderByName(RegionStatus status);

    Optional<Region> findByNameIgnoreCase(String name);
}
