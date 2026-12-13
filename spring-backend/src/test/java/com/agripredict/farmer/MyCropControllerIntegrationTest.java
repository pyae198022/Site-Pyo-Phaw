package com.agripredict.farmer;

import com.agripredict.auth.security.JwtService;
import com.agripredict.farmer.entity.Crop;
import com.agripredict.farmer.entity.CropCategory;
import com.agripredict.farmer.entity.CropCategoryStatus;
import com.agripredict.farmer.entity.CropStatus;
import com.agripredict.farmer.entity.Farm;
import com.agripredict.farmer.entity.FarmCrop;
import com.agripredict.farmer.entity.FarmCropStatus;
import com.agripredict.farmer.entity.FarmStatus;
import com.agripredict.farmer.entity.FarmerProfile;
import com.agripredict.farmer.entity.FarmerProfileStatus;
import com.agripredict.farmer.repository.CropCategoryRepository;
import com.agripredict.farmer.repository.CropRepository;
import com.agripredict.farmer.repository.FarmCropRepository;
import com.agripredict.farmer.repository.FarmRepository;
import com.agripredict.farmer.repository.FarmerProfileRepository;
import com.agripredict.location.entity.Region;
import com.agripredict.location.entity.Township;
import com.agripredict.location.repository.RegionRepository;
import com.agripredict.location.repository.TownshipRepository;
import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import com.agripredict.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end tests for {@code GET /api/v1/my/crops} — the personalized crop
 * list (planting crops + profile crops) that powers the "my crops" section
 * of the cultivation-guides page.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MyCropControllerIntegrationTest {

    private static final String MY_CROPS_URL = "/api/v1/my/crops";
    private static final String AUTH = HttpHeaders.AUTHORIZATION;

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private FarmerProfileRepository farmerProfileRepository;
    @Autowired private FarmRepository farmRepository;
    @Autowired private FarmCropRepository farmCropRepository;
    @Autowired private CropRepository cropRepository;
    @Autowired private CropCategoryRepository cropCategoryRepository;
    @Autowired private RegionRepository regionRepository;
    @Autowired private TownshipRepository townshipRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtService jwtService;

    private final List<UUID> createdCropIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        cleanUp();
    }

    @AfterEach
    void tearDown() {
        cleanUp();
    }

    @Test
    void listsPlantingCropsAndProfileCrops() throws Exception {
        Region region = regionRepository.saveAndFlush(new Region("Yangon"));
        Township township = townshipRepository.saveAndFlush(
                new Township(region, "Hlaing", "လှိုင်", "MMR013040"));
        User user = saveUser("mycrops.farmer@example.com");
        FarmerProfile profile = saveProfile(user);

        CropCategory category = cropCategoryRepository.saveAndFlush(
                new CropCategory("Cat " + UUID.randomUUID(), null, CropCategoryStatus.ACTIVE));
        Crop paddy = saveCrop(Crop.official(category.getId(), "Paddy", CropStatus.ACTIVE));
        Crop wheat = saveCrop(Crop.official(category.getId(), "Wheat", CropStatus.ACTIVE));
        Crop custom = saveCrop(Crop.custom(
                category.getId(), profile.getId(), "My Bean", CropStatus.ACTIVE));

        Farm farm = farmRepository.saveAndFlush(
                new Farm(profile, township, "Farm A", new BigDecimal("5.000")));
        farm.setStatus(FarmStatus.ACTIVE);
        farm = farmRepository.saveAndFlush(farm);

        farmCropRepository.saveAndFlush(
                withStatus(new FarmCrop(farm, paddy, new BigDecimal("2.000")),
                        FarmCropStatus.GROWING));
        // Harvested rows must NOT appear as planting crops.
        farmCropRepository.saveAndFlush(
                withStatus(new FarmCrop(farm, wheat, new BigDecimal("1.000")),
                        FarmCropStatus.HARVESTED));

        mockMvc.perform(MockMvcRequestBuilders.get(MY_CROPS_URL)
                        .header(AUTH, bearer(user)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                // Planted crops sort first.
                .andExpect(jsonPath("$[0].cropId").value(paddy.getId().toString()))
                .andExpect(jsonPath("$[0].name").value("Paddy"))
                .andExpect(jsonPath("$[0].planted").value(true))
                .andExpect(jsonPath("$[0].profileCrop").value(false))
                .andExpect(jsonPath("$[1].cropId").value(custom.getId().toString()))
                .andExpect(jsonPath("$[1].name").value("My Bean"))
                .andExpect(jsonPath("$[1].planted").value(false))
                .andExpect(jsonPath("$[1].profileCrop").value(true));
    }

    @Test
    void plannedFarmCropsCountAsPlantingCrops() throws Exception {
        Region region = regionRepository.saveAndFlush(new Region("Yangon"));
        Township township = townshipRepository.saveAndFlush(
                new Township(region, "Hlaing", "လှိုင်", "MMR013040"));
        User user = saveUser("mycrops.planned@example.com");
        FarmerProfile profile = saveProfile(user);

        CropCategory category = cropCategoryRepository.saveAndFlush(
                new CropCategory("Cat " + UUID.randomUUID(), null, CropCategoryStatus.ACTIVE));
        Crop paddy = saveCrop(Crop.official(category.getId(), "Paddy", CropStatus.ACTIVE));

        Farm farm = farmRepository.saveAndFlush(
                new Farm(profile, township, "Farm B", new BigDecimal("3.000")));
        farm.setStatus(FarmStatus.ACTIVE);
        farm = farmRepository.saveAndFlush(farm);
        farmCropRepository.saveAndFlush(
                withStatus(new FarmCrop(farm, paddy, new BigDecimal("1.500")),
                        FarmCropStatus.PLANNED));

        mockMvc.perform(MockMvcRequestBuilders.get(MY_CROPS_URL)
                        .header(AUTH, bearer(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].planted").value(true));
    }

    @Test
    void farmerWithoutProfileGetsEmptyList() throws Exception {
        User user = saveUser("mycrops.noprofile@example.com");

        mockMvc.perform(MockMvcRequestBuilders.get(MY_CROPS_URL)
                        .header(AUTH, bearer(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void unauthenticatedAccessIsUnauthorized() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get(MY_CROPS_URL))
                .andExpect(status().isUnauthorized());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Crop saveCrop(Crop crop) {
        Crop saved = cropRepository.saveAndFlush(crop);
        createdCropIds.add(saved.getId());
        return saved;
    }

    private static FarmCrop withStatus(FarmCrop farmCrop, FarmCropStatus status) {
        farmCrop.setStatus(status);
        return farmCrop;
    }

    private User saveUser(String email) {
        return userRepository.saveAndFlush(
                new User(email, passwordEncoder.encode("secret123"), UserRole.FARMER));
    }

    private FarmerProfile saveProfile(User user) {
        FarmerProfile profile = new FarmerProfile(user);
        profile.setStatus(FarmerProfileStatus.ACTIVE);
        return farmerProfileRepository.saveAndFlush(profile);
    }

    private String bearer(User user) {
        return "Bearer " + jwtService.generateAccessToken(user);
    }

    private void cleanUp() {
        farmCropRepository.deleteAll();
        farmRepository.deleteAll();
        if (!createdCropIds.isEmpty()) {
            cropRepository.deleteAllById(createdCropIds);
            createdCropIds.clear();
        }
        farmerProfileRepository.deleteAll();
        townshipRepository.deleteAll();
        regionRepository.deleteAll();
        userRepository.deleteAll();
    }
}
