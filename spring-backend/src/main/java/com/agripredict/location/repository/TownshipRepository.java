package com.agripredict.location.repository;

import com.agripredict.location.entity.Township;
import com.agripredict.location.entity.TownshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Persistence access for {@link Township}. Business logic belongs in services.
 *
 * <p>Queries use {@code region.id} through the {@code townships.region_id}
 * foreign key. The {@code (region_id, name)} unique constraint backs the
 * region-scoped lookups.</p>
 */
@Repository
public interface TownshipRepository extends JpaRepository<Township, UUID> {

    List<Township> findByRegionIdOrderByName(UUID regionId);

    List<Township> findByRegionIdAndStatusOrderByName(UUID regionId, TownshipStatus status);

    Optional<Township> findBySourcePcode(String sourcePcode);
}
