package com.agripredict.farmer.repository;

import com.agripredict.farmer.entity.FarmerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Persistence access for {@link FarmerProfile}. Business logic belongs in
 * services.
 *
 * <p>{@code userId} dereferences {@code FarmerProfile.user.id}; the unique
 * constraint on {@code user_id} backs the one-profile-per-user rule.</p>
 */
@Repository
public interface FarmerProfileRepository extends JpaRepository<FarmerProfile, UUID> {

    Optional<FarmerProfile> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);
}
