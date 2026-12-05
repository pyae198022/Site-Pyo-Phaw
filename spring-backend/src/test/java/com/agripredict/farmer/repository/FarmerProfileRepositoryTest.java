package com.agripredict.farmer.repository;

import com.agripredict.farmer.entity.FarmerProfile;
import com.agripredict.farmer.entity.FarmerProfileStatus;
import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import com.agripredict.user.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.hibernate.PropertyValueException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class FarmerProfileRepositoryTest {

    @Autowired
    private FarmerProfileRepository farmerProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistsProfileAndGeneratesUuidWithoutDatabaseDefault() {
        User user = saveUser("farmer@example.com");

        FarmerProfile saved = farmerProfileRepository.saveAndFlush(new FarmerProfile(user));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getStatus()).isEqualTo(FarmerProfileStatus.ACTIVE);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(saved.getFullName()).isNull();
        assertThat(saved.getPhoneNumber()).isNull();
        assertThat(saved.getAddressLine1()).isNull();
        assertThat(saved.getAddressLine2()).isNull();
    }

    @Test
    void persistsNullableProfileFields() {
        User user = saveUser("farmer@example.com");

        FarmerProfile profile = new FarmerProfile(user);
        profile.setFullName("Aung Aung");
        profile.setPhoneNumber("+959123456789");
        profile.setAddressLine1("No. 1, Main Road");
        profile.setAddressLine2("Hlaing Township");
        FarmerProfile saved = farmerProfileRepository.saveAndFlush(profile);

        entityManager.flush();
        entityManager.clear();

        FarmerProfile found = farmerProfileRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getFullName()).isEqualTo("Aung Aung");
        assertThat(found.getPhoneNumber()).isEqualTo("+959123456789");
        assertThat(found.getAddressLine1()).isEqualTo("No. 1, Main Road");
        assertThat(found.getAddressLine2()).isEqualTo("Hlaing Township");
    }

    @Test
    void loadsUserRelationship() {
        User user = saveUser("farmer@example.com");

        FarmerProfile saved = farmerProfileRepository.saveAndFlush(new FarmerProfile(user));

        entityManager.flush();
        entityManager.clear();

        FarmerProfile found = farmerProfileRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getUser().getId()).isEqualTo(user.getId());
        assertThat(found.getUser().getEmail()).isEqualTo("farmer@example.com");
        assertThat(found.getUser().getRole()).isEqualTo(UserRole.FARMER);
    }

    @Test
    void persistsStatusAsString() {
        User user = saveUser("farmer@example.com");

        FarmerProfile profile = new FarmerProfile(user);
        profile.setStatus(FarmerProfileStatus.ARCHIVED);
        FarmerProfile saved = farmerProfileRepository.saveAndFlush(profile);

        Object status = entityManager
                .createNativeQuery("select status from farmer_profiles where id = :id")
                .setParameter("id", saved.getId())
                .getSingleResult();

        assertThat(status).isEqualTo("ARCHIVED");
    }

    @Test
    void findsProfileByUserIdAndChecksExistence() {
        User user = saveUser("farmer@example.com");
        FarmerProfile saved = farmerProfileRepository.saveAndFlush(new FarmerProfile(user));

        Optional<FarmerProfile> found = farmerProfileRepository.findByUserId(user.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(saved.getId());
        assertThat(farmerProfileRepository.existsByUserId(user.getId())).isTrue();
        assertThat(farmerProfileRepository.existsByUserId(UUID.randomUUID())).isFalse();
    }

    @Test
    void enforcesOneProfilePerUser() {
        User user = saveUser("farmer@example.com");
        farmerProfileRepository.saveAndFlush(new FarmerProfile(user));

        assertThatThrownBy(() ->
                farmerProfileRepository.saveAndFlush(new FarmerProfile(user)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsNullUser() {
        assertThatThrownBy(() ->
                farmerProfileRepository.saveAndFlush(new FarmerProfile(null)))
                .isInstanceOfAny(
                        PropertyValueException.class,
                        DataIntegrityViolationException.class);
    }

    private User saveUser(String email) {
        return userRepository.saveAndFlush(
                new User(email, "hashed-password", UserRole.FARMER));
    }
}
