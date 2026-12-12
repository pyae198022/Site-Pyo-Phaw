package com.agripredict.user.repository;

import com.agripredict.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Persistence access for {@link User}. Business logic belongs in services.
 *
 * <p>{@code findById(UUID)} is inherited from {@link JpaRepository}. Email
 * lookups are case-insensitive; the database's unique expression index on
 * {@code lower(email)} remains the final duplicate protection.</p>
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    Optional<User> findByPhoneNumber(String phoneNumber);

    boolean existsByPhoneNumber(String phoneNumber);
}
