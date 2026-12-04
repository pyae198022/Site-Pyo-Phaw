package com.agripredict.location.repository;

import com.agripredict.location.entity.Region;
import com.agripredict.location.entity.Township;
import com.agripredict.location.entity.TownshipStatus;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class TownshipRepositoryTest {

    @Autowired
    private TownshipRepository townshipRepository;

    @Autowired
    private RegionRepository regionRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistsTownshipAndLoadsRegionRelationship() {
        Region region = regionRepository.saveAndFlush(new Region("Yangon"));

        Township saved = townshipRepository.saveAndFlush(new Township(region, "Hlaing"));
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getStatus()).isEqualTo(TownshipStatus.ACTIVE);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();

        entityManager.flush();
        entityManager.clear();

        Township found = townshipRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getRegion().getId()).isEqualTo(region.getId());
        assertThat(found.getRegion().getName()).isEqualTo("Yangon");
    }

    @Test
    void persistsStatusAsString() {
        Region region = regionRepository.saveAndFlush(new Region("Bago"));
        Township saved = townshipRepository.saveAndFlush(new Township(region, "Bago"));

        Object status = entityManager
                .createNativeQuery("select status from townships where id = :id")
                .setParameter("id", saved.getId())
                .getSingleResult();

        assertThat(status).isEqualTo("ACTIVE");
    }

    @Test
    void findsTownshipsByRegionOrderedByName() {
        Region yangon = regionRepository.saveAndFlush(new Region("Yangon"));
        Region bago = regionRepository.saveAndFlush(new Region("Bago"));

        townshipRepository.saveAllAndFlush(List.of(
                new Township(yangon, "Insein"),
                new Township(yangon, "Hlaing"),
                new Township(bago, "Bago")));

        List<Township> townships = townshipRepository.findByRegionIdOrderByName(yangon.getId());

        assertThat(townships).extracting(Township::getName)
                .containsExactly("Hlaing", "Insein");
    }

    @Test
    void findsTownshipsByRegionAndStatusOrderedByName() {
        Region yangon = regionRepository.saveAndFlush(new Region("Yangon"));

        Township active = new Township(yangon, "Hlaing");
        Township inactive = new Township(yangon, "Insein");
        inactive.setStatus(TownshipStatus.INACTIVE);

        townshipRepository.saveAllAndFlush(List.of(active, inactive));

        List<Township> townships = townshipRepository
                .findByRegionIdAndStatusOrderByName(yangon.getId(), TownshipStatus.ACTIVE);

        assertThat(townships).extracting(Township::getName)
                .containsExactly("Hlaing");
    }
}
