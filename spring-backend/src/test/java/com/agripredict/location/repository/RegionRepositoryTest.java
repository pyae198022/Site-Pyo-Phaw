package com.agripredict.location.repository;

import com.agripredict.location.entity.Region;
import com.agripredict.location.entity.RegionStatus;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class RegionRepositoryTest {

    @Autowired
    private RegionRepository regionRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistsRegionAndGeneratesUuidWithoutDatabaseDefault() {
        Region saved = regionRepository.saveAndFlush(new Region("Yangon"));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getStatus()).isEqualTo(RegionStatus.ACTIVE);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }

    @Test
    void persistsStatusAsString() {
        Region saved = regionRepository.saveAndFlush(new Region("Bago"));

        Object status = entityManager
                .createNativeQuery("select status from regions where id = :id")
                .setParameter("id", saved.getId())
                .getSingleResult();

        assertThat(status).isEqualTo("ACTIVE");
    }

    @Test
    void findsRegionsByStatusOrderedByName() {
        regionRepository.saveAllAndFlush(List.of(
                new Region("Yangon"),
                new Region("Bago")));

        Region inactive = new Region("Chin");
        inactive.setStatus(RegionStatus.INACTIVE);
        regionRepository.saveAndFlush(inactive);

        List<Region> active = regionRepository.findByStatusOrderByName(RegionStatus.ACTIVE);

        assertThat(active).extracting(Region::getName)
                .containsExactly("Bago", "Yangon");
    }

    @Test
    void findsRegionByNameCaseInsensitively() {
        regionRepository.saveAndFlush(new Region("Mandalay"));

        Optional<Region> found = regionRepository.findByNameIgnoreCase("MANDALAY");

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Mandalay");
    }
}
