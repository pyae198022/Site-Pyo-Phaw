package com.agripredict.farmer.repository;

import com.agripredict.farmer.entity.Farm;
import com.agripredict.farmer.entity.FarmStatus;
import com.agripredict.farmer.entity.FarmerProfile;
import com.agripredict.location.entity.Region;
import com.agripredict.location.entity.Township;
import com.agripredict.location.repository.RegionRepository;
import com.agripredict.location.repository.TownshipRepository;
import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import com.agripredict.user.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.hibernate.PropertyValueException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class FarmRepositoryTest {

    @Autowired
    private FarmRepository farmRepository;

    @Autowired
    private FarmerProfileRepository farmerProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RegionRepository regionRepository;

    @Autowired
    private TownshipRepository townshipRepository;

    @Autowired
    private EntityManager entityManager;

    private Township township;
    private FarmerProfile farmer;

    @BeforeEach
    void setUp() {
        Region region = regionRepository.saveAndFlush(new Region("Yangon"));
        township = townshipRepository.saveAndFlush(
                new Township(region, "Hlaing", "လှိုင်", "MMR013040"));
        farmer = createFarmer("farmer@example.com");
    }

    @Test
    void persistsFarmAndGeneratesUuid() {
        Farm farm = newFarm(farmer);

        Farm saved = farmRepository.saveAndFlush(farm);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getFarmer().getId()).isEqualTo(farmer.getId());
        assertThat(saved.getTownship().getId()).isEqualTo(township.getId());
        assertThat(saved.getName()).isEqualTo("Home Farm");
        assertThat(saved.getAreaAcres()).isEqualByComparingTo("5.500");
        assertThat(saved.getStatus()).isEqualTo(FarmStatus.ACTIVE);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }

    @Test
    void loadsFarmerAndTownshipRelationships() {
        Farm saved = farmRepository.saveAndFlush(newFarm(farmer));

        entityManager.flush();
        entityManager.clear();

        Farm found = farmRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getFarmer().getId()).isEqualTo(farmer.getId());
        assertThat(found.getFarmer().getUser().getEmail()).isEqualTo("farmer@example.com");
        assertThat(found.getTownship().getId()).isEqualTo(township.getId());
        assertThat(found.getTownship().getName()).isEqualTo("Hlaing");
    }

    @Test
    void persistsFarmWithoutGps() {
        Farm saved = farmRepository.saveAndFlush(newFarm(farmer));

        entityManager.flush();
        entityManager.clear();

        Farm found = farmRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getLatitude()).isNull();
        assertThat(found.getLongitude()).isNull();
    }

    @Test
    void mapsGpsAndAreaPrecisely() {
        Farm farm = newFarm(farmer);
        farm.setLatitude(new BigDecimal("16.8409000"));
        farm.setLongitude(new BigDecimal("96.1735000"));
        Farm saved = farmRepository.saveAndFlush(farm);

        entityManager.flush();
        entityManager.clear();

        Farm found = farmRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getAreaAcres()).isEqualByComparingTo("5.500");
        assertThat(found.getLatitude()).isEqualByComparingTo("16.8409000");
        assertThat(found.getLongitude()).isEqualByComparingTo("96.1735000");
    }

    @Test
    void persistsStatusAsString() {
        Farm farm = newFarm(farmer);
        farm.setStatus(FarmStatus.ARCHIVED);
        Farm saved = farmRepository.saveAndFlush(farm);

        Object status = entityManager
                .createNativeQuery("select status from farms where id = :id")
                .setParameter("id", saved.getId())
                .getSingleResult();

        assertThat(status).isEqualTo("ARCHIVED");
    }

    @Test
    void findsFarmsByFarmerProfile() {
        FarmerProfile otherFarmer = createFarmer("other@example.com");
        Farm home = farmRepository.saveAndFlush(newFarm(farmer));
        Farm second = farmRepository.saveAndFlush(
                new Farm(farmer, township, "Second Farm", new BigDecimal("2.000")));
        farmRepository.saveAndFlush(
                new Farm(otherFarmer, township, "Other Farm", new BigDecimal("3.000")));

        List<Farm> farms = farmRepository.findByFarmerId(farmer.getId());

        assertThat(farms).hasSize(2);
        assertThat(farms).extracting(Farm::getId)
                .containsExactlyInAnyOrder(home.getId(), second.getId());
        assertThat(farms).extracting(farm -> farm.getFarmer().getId())
                .containsOnly(farmer.getId());
    }

    @Test
    void findsFarmByIdAndFarmerProfile() {
        FarmerProfile otherFarmer = createFarmer("other@example.com");
        Farm saved = farmRepository.saveAndFlush(newFarm(farmer));

        assertThat(farmRepository.findByIdAndFarmerId(saved.getId(), farmer.getId()))
                .isPresent();
        assertThat(farmRepository.findByIdAndFarmerId(saved.getId(), otherFarmer.getId()))
                .isEmpty();
        assertThat(farmRepository.findByIdAndFarmerId(UUID.randomUUID(), farmer.getId()))
                .isEmpty();
    }

    @Test
    void rejectsNullFarmer() {
        assertThatThrownBy(() -> farmRepository.saveAndFlush(
                new Farm(null, township, "No Farmer", new BigDecimal("1.000"))))
                .isInstanceOfAny(
                        PropertyValueException.class,
                        DataIntegrityViolationException.class);
    }

    @Test
    void rejectsNullTownship() {
        assertThatThrownBy(() -> farmRepository.saveAndFlush(
                new Farm(farmer, null, "No Township", new BigDecimal("1.000"))))
                .isInstanceOfAny(
                        PropertyValueException.class,
                        DataIntegrityViolationException.class);
    }

    @Test
    void rejectsEmptyName() {
        assertThatThrownBy(() -> farmRepository.saveAndFlush(
                new Farm(farmer, township, "", new BigDecimal("1.000"))))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsNonPositiveArea() {
        assertThatThrownBy(() -> farmRepository.saveAndFlush(
                new Farm(farmer, township, "Zero Area", new BigDecimal("0.000"))))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsUnpairedGps() {
        Farm farm = newFarm(farmer);
        farm.setLatitude(new BigDecimal("16.8409000"));

        assertThatThrownBy(() -> farmRepository.saveAndFlush(farm))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsOutOfRangeGps() {
        Farm farm = newFarm(farmer);
        farm.setLatitude(new BigDecimal("91.0000000"));
        farm.setLongitude(new BigDecimal("96.1735000"));

        assertThatThrownBy(() -> farmRepository.saveAndFlush(farm))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void findsFarmsByFarmerAndStatus() {
        Farm active = farmRepository.saveAndFlush(newFarm(farmer));
        Farm archivedFarm = new Farm(farmer, township, "Old Farm", new BigDecimal("2.000"));
        archivedFarm.setStatus(FarmStatus.ARCHIVED);
        Farm archived = farmRepository.saveAndFlush(archivedFarm);
        FarmerProfile otherFarmer = createFarmer("other.status@example.com");
        farmRepository.saveAndFlush(
                new Farm(otherFarmer, township, "Other Farm", new BigDecimal("3.000")));

        List<Farm> activeFarms = farmRepository
                .findByFarmerIdAndStatusOrderByCreatedAtDesc(
                        farmer.getId(), FarmStatus.ACTIVE);
        List<Farm> archivedFarms = farmRepository
                .findByFarmerIdAndStatusOrderByCreatedAtDesc(
                        farmer.getId(), FarmStatus.ARCHIVED);

        assertThat(activeFarms).extracting(Farm::getId).containsExactly(active.getId());
        assertThat(archivedFarms).extracting(Farm::getId).containsExactly(archived.getId());
    }

    @Test
    void checksExistenceByFarmAndFarmer() {
        Farm saved = farmRepository.saveAndFlush(newFarm(farmer));
        FarmerProfile otherFarmer = createFarmer("other.exists@example.com");

        assertThat(farmRepository.existsByIdAndFarmerId(saved.getId(), farmer.getId()))
                .isTrue();
        assertThat(farmRepository.existsByIdAndFarmerId(saved.getId(), otherFarmer.getId()))
                .isFalse();
        assertThat(farmRepository.existsByIdAndFarmerId(UUID.randomUUID(), farmer.getId()))
                .isFalse();
    }

    private Farm newFarm(FarmerProfile owner) {
        return new Farm(owner, township, "Home Farm", new BigDecimal("5.500"));
    }

    private FarmerProfile createFarmer(String email) {
        User user = userRepository.saveAndFlush(
                new User(email, "hashed-password", UserRole.FARMER));
        return farmerProfileRepository.saveAndFlush(new FarmerProfile(user));
    }
}
