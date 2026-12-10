package com.agripredict.location.repository;

import com.agripredict.location.entity.Region;
import com.agripredict.location.entity.Township;
import com.agripredict.location.entity.TownshipStatus;
import jakarta.persistence.EntityManager;
import org.hibernate.PropertyValueException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

        Township saved = townshipRepository.saveAndFlush(
                township(region, "Hlaing", "လှိုင်", "MMR013040"));
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Hlaing");
        assertThat(saved.getNameMm()).isEqualTo("လှိုင်");
        assertThat(saved.getSourcePcode()).isEqualTo("MMR013040");
        assertThat(saved.getStatus()).isEqualTo(TownshipStatus.ACTIVE);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();

        entityManager.flush();
        entityManager.clear();

        Township found = townshipRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getRegion().getId()).isEqualTo(region.getId());
        assertThat(found.getRegion().getName()).isEqualTo("Yangon");
        assertThat(found.getNameMm()).isEqualTo("လှိုင်");
        assertThat(found.getSourcePcode()).isEqualTo("MMR013040");
    }

    @Test
    void persistsStatusAsString() {
        Region region = regionRepository.saveAndFlush(new Region("Bago"));
        Township saved = townshipRepository.saveAndFlush(
                township(region, "Bago", "ပဲခူး", "MMR007001"));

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
                township(yangon, "Insein", "အင်းစိန်", "MMR013001"),
                township(yangon, "Hlaing", "လှိုင်", "MMR013040"),
                township(bago, "Bago", "ပဲခူး", "MMR007001")));

        List<Township> townships = townshipRepository.findByRegionIdOrderByName(yangon.getId());

        assertThat(townships).extracting(Township::getName)
                .containsExactly("Hlaing", "Insein");
    }

    @Test
    void findsTownshipsByRegionAndStatusOrderedByName() {
        Region yangon = regionRepository.saveAndFlush(new Region("Yangon"));

        Township active = township(yangon, "Hlaing", "လှိုင်", "MMR013040");
        Township inactive = township(yangon, "Insein", "အင်းစိန်", "MMR013001");
        inactive.setStatus(TownshipStatus.INACTIVE);

        townshipRepository.saveAllAndFlush(List.of(active, inactive));

        List<Township> townships = townshipRepository
                .findByRegionIdAndStatusOrderByName(yangon.getId(), TownshipStatus.ACTIVE);

        assertThat(townships).extracting(Township::getName)
                .containsExactly("Hlaing");
    }

    @Test
    void findsTownshipBySourcePcode() {
        Region region = regionRepository.saveAndFlush(new Region("Yangon"));
        Township saved = townshipRepository.saveAndFlush(
                township(region, "Hlaing", "လှိုင်", "MMR013040"));

        assertThat(townshipRepository.findBySourcePcode("MMR013040"))
                .contains(saved);
        assertThat(townshipRepository.findBySourcePcode("MMR999999"))
                .isEmpty();
    }

    @Test
    void rejectsDuplicateSourcePcode() {
        Region yangon = regionRepository.saveAndFlush(new Region("Yangon"));
        Region bago = regionRepository.saveAndFlush(new Region("Bago"));

        townshipRepository.saveAndFlush(
                township(yangon, "Hlaing", "လှိုင်", "MMR013040"));

        assertThatThrownBy(() -> townshipRepository.saveAndFlush(
                township(bago, "Bago", "ပဲခူး", "MMR013040")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsDuplicateEnglishNameWithinRegion() {
        Region yangon = regionRepository.saveAndFlush(new Region("Yangon"));

        townshipRepository.saveAndFlush(
                township(yangon, "Hlaing", "လှိုင်", "MMR013040"));

        assertThatThrownBy(() -> townshipRepository.saveAndFlush(
                township(yangon, "Hlaing", "အခြား", "MMR013999")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsNullNameMm() {
        Region region = regionRepository.saveAndFlush(new Region("Yangon"));

        assertThatThrownBy(() -> townshipRepository.saveAndFlush(
                township(region, "Hlaing", null, "MMR013040")))
                .isInstanceOfAny(
                        PropertyValueException.class,
                        DataIntegrityViolationException.class);
    }

    @Test
    void rejectsNullSourcePcode() {
        Region region = regionRepository.saveAndFlush(new Region("Yangon"));

        assertThatThrownBy(() -> townshipRepository.saveAndFlush(
                township(region, "Hlaing", "လှိုင်", null)))
                .isInstanceOfAny(
                        PropertyValueException.class,
                        DataIntegrityViolationException.class);
    }

    private Township township(Region region, String name, String nameMm, String sourcePcode) {
        return new Township(region, name, nameMm, sourcePcode);
    }
}
