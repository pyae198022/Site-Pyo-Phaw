package com.agripredict.farmer;

import com.agripredict.auth.security.JwtService;
import com.agripredict.farmer.entity.Farm;
import com.agripredict.farmer.entity.FarmStatus;
import com.agripredict.farmer.entity.FarmCrop;
import com.agripredict.farmer.entity.FarmCropStatus;
import com.agripredict.farmer.entity.FarmerProfile;
import com.agripredict.farmer.entity.FarmerProfileStatus;
import com.agripredict.farmer.entity.Crop;
import com.agripredict.farmer.entity.CropType;
import com.agripredict.farmer.entity.CropStatus;
import com.agripredict.farmer.entity.CropVariety;
import com.agripredict.farmer.repository.FarmCropRepository;
import com.agripredict.farmer.repository.FarmRepository;
import com.agripredict.farmer.repository.FarmerProfileRepository;
import com.agripredict.farmer.repository.CropRepository;
import com.agripredict.farmer.repository.CropVarietyRepository;
import com.agripredict.location.entity.Region;
import com.agripredict.location.entity.Township;
import com.agripredict.location.entity.TownshipStatus;
import com.agripredict.location.repository.RegionRepository;
import com.agripredict.location.repository.TownshipRepository;
import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import com.agripredict.user.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FarmCropControllerIntegrationTest {

    private static final String FARM_CROPS_URL = "/api/v1/farm-crops";
    private static final String AUTH = HttpHeaders.AUTHORIZATION;
    private static final MediaType JSON = MediaType.APPLICATION_JSON;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FarmerProfileRepository farmerProfileRepository;

    @Autowired
    private FarmRepository farmRepository;

    @Autowired
    private FarmCropRepository farmCropRepository;

    @Autowired
    private CropRepository cropRepository;

    @Autowired
    private CropVarietyRepository cropVarietyRepository;

    @Autowired
    private RegionRepository regionRepository;

    @Autowired
    private TownshipRepository townshipRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private Region yangon;
    private Township hlaing;
    private Township dala;

    private User farmerA;
    private User farmerB;
    private User farmerNoProfile;
    private User farmerArchived;

    private FarmerProfile profileA;
    private FarmerProfile profileB;
    private FarmerProfile profileArchived;

    private Crop paddyCrop;
    private Crop wheatCrop;

    private Farm farmA;
    private Farm farmB;

    private String tokenA;
    private String tokenB;
    private String tokenNoProfile;
    private String tokenArchived;

    @BeforeEach
    void setUp() {
        cleanUp();
    }

    @AfterEach
    void tearDown() {
        cleanUp();
    }

    @Test
    void farmerCreatesCropOnOwnFarm() throws Exception {
        yangon = regionRepository.saveAndFlush(new Region("Yangon"));
        hlaing = townshipRepository.saveAndFlush(
                new Township(yangon, "Hlaing", "လှိုင်", "MMR013040"));
        dala = townshipRepository.saveAndFlush(
                new Township(yangon, "Dala", "ဒလ", "MMR013030"));

        farmerA = saveUser("farmer.a@example.com", UserRole.FARMER);
        farmerB = saveUser("farmer.b@example.com", UserRole.FARMER);
        farmerNoProfile = saveUser("farmer.noprofile@example.com", UserRole.FARMER);
        farmerArchived = saveUser("farmer.archived@example.com", UserRole.FARMER);

        profileA = saveProfile(farmerA, FarmerProfileStatus.ACTIVE);
        profileB = saveProfile(farmerB, FarmerProfileStatus.ACTIVE);
        profileArchived = saveProfile(farmerArchived, FarmerProfileStatus.ARCHIVED);

        paddyCrop = Crop.official(yangon.getId(), "Paddy", CropStatus.ACTIVE);
        paddyCrop = cropRepository.save(paddyCrop);

        wheatCrop = Crop.official(yangon.getId(), "Wheat", CropStatus.ACTIVE);
        wheatCrop = cropRepository.save(wheatCrop);

        farmA = new Farm(profileA, hlaing, "Farm A", new BigDecimal("5.000"));
        farmA.setStatus(FarmStatus.ACTIVE);
        farmA = farmRepository.saveAndFlush(farmA);

        farmB = new Farm(profileB, hlaing, "Farm B", new BigDecimal("3.000"));
        farmB.setStatus(FarmStatus.ACTIVE);
        farmB = farmRepository.saveAndFlush(farmB);

        tokenA = bearer(farmerA);
        tokenB = bearer(farmerB);
        tokenNoProfile = bearer(farmerNoProfile);
        tokenArchived = bearer(farmerArchived);

        mockMvc.perform(MockMvcRequestBuilders.post(FARM_CROPS_URL)
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content("{\"farmId\":\"" + farmA.getId() + "\",\"cropId\":\"" + paddyCrop.getId() + "\",\"sownAreaAcres\":\"2.500\"}"))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(JSON))
                .andExpect(header().exists(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.farmId").value(farmA.getId().toString()))
                .andExpect(jsonPath("$.cropId").value(paddyCrop.getId().toString()))
                .andExpect(jsonPath("$.sownAreaAcres").value(2.5));

        FarmCrop saved = farmCropRepository.findByFarm_IdAndCrop_Id(farmA.getId(), paddyCrop.getId()).get(0);
        assertThat(saved.getFarm().getId()).isEqualTo(farmA.getId());
        assertThat(saved.getCrop().getId()).isEqualTo(paddyCrop.getId());
    }

    @Test
    void farmerCreatesCropOnAnotherFarmersFarmIsRejected() throws Exception {
        yangon = regionRepository.saveAndFlush(new Region("Yangon"));
        hlaing = townshipRepository.saveAndFlush(
                new Township(yangon, "Hlaing", "လှိုင်", "MMR013040"));
        dala = townshipRepository.saveAndFlush(
                new Township(yangon, "Dala", "ဒလ", "MMR013030"));

        farmerA = saveUser("farmer.a@example.com", UserRole.FARMER);
        farmerB = saveUser("farmer.b@example.com", UserRole.FARMER);
        farmerNoProfile = saveUser("farmer.noprofile@example.com", UserRole.FARMER);
        farmerArchived = saveUser("farmer.archived@example.com", UserRole.FARMER);

        profileA = saveProfile(farmerA, FarmerProfileStatus.ACTIVE);
        profileB = saveProfile(farmerB, FarmerProfileStatus.ACTIVE);
        profileArchived = saveProfile(farmerArchived, FarmerProfileStatus.ARCHIVED);

        paddyCrop = Crop.official(yangon.getId(), "Paddy", CropStatus.ACTIVE);
        paddyCrop = cropRepository.save(paddyCrop);

        farmA = new Farm(profileA, hlaing, "Farm A", new BigDecimal("5.000"));
        farmA.setStatus(FarmStatus.ACTIVE);
        farmA = farmRepository.saveAndFlush(farmA);

        farmB = new Farm(profileB, hlaing, "Farm B", new BigDecimal("3.000"));
        farmB.setStatus(FarmStatus.ACTIVE);
        farmB = farmRepository.saveAndFlush(farmB);

        tokenA = bearer(farmerA);
        tokenB = bearer(farmerB);
        tokenNoProfile = bearer(farmerNoProfile);
        tokenArchived = bearer(farmerArchived);

        mockMvc.perform(MockMvcRequestBuilders.post(FARM_CROPS_URL)
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content("{\"farmId\":\"" + farmB.getId() + "\",\"cropId\":\"" + paddyCrop.getId() + "\",\"sownAreaAcres\":\"2.500\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void farmerListsOwnFarmCrops() throws Exception {
        yangon = regionRepository.saveAndFlush(new Region("Yangon"));
        hlaing = townshipRepository.saveAndFlush(
                new Township(yangon, "Hlaing", "လှိုင်", "MMR013040"));
        dala = townshipRepository.saveAndFlush(
                new Township(yangon, "Dala", "ဒလ", "MMR013030"));

        farmerA = saveUser("farmer.a@example.com", UserRole.FARMER);
        farmerB = saveUser("farmer.b@example.com", UserRole.FARMER);
        farmerNoProfile = saveUser("farmer.noprofile@example.com", UserRole.FARMER);
        farmerArchived = saveUser("farmer.archived@example.com", UserRole.FARMER);

        profileA = saveProfile(farmerA, FarmerProfileStatus.ACTIVE);
        profileB = saveProfile(farmerB, FarmerProfileStatus.ACTIVE);
        profileArchived = saveProfile(farmerArchived, FarmerProfileStatus.ARCHIVED);

        paddyCrop = Crop.official(yangon.getId(), "Paddy", CropStatus.ACTIVE);
        paddyCrop = cropRepository.save(paddyCrop);

        farmA = new Farm(profileA, hlaing, "Farm A", new BigDecimal("5.000"));
        farmA.setStatus(FarmStatus.ACTIVE);
        farmA = farmRepository.saveAndFlush(farmA);

        farmB = new Farm(profileB, hlaing, "Farm B", new BigDecimal("3.000"));
        farmB.setStatus(FarmStatus.ACTIVE);
        farmB = farmRepository.saveAndFlush(farmB);

        tokenA = bearer(farmerA);
        tokenB = bearer(farmerB);
        tokenNoProfile = bearer(farmerNoProfile);
        tokenArchived = bearer(farmerArchived);

        mockMvc.perform(MockMvcRequestBuilders.get(FARM_CROPS_URL + "/farm/" + farmA.getId())
                        .header(AUTH, tokenA))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(JSON))
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(MockMvcRequestBuilders.post(FARM_CROPS_URL)
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content("{\"farmId\":\"" + farmA.getId() + "\",\"cropId\":\"" + paddyCrop.getId() + "\",\"sownAreaAcres\":\"2.500\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(MockMvcRequestBuilders.get(FARM_CROPS_URL + "/farm/" + farmA.getId())
                        .header(AUTH, tokenA))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].farmId").value(farmA.getId().toString()))
                .andExpect(jsonPath("$[0].cropId").value(paddyCrop.getId().toString()));
    }

    @Test
    void farmerAttemptsToListAnotherFarmersCropsIsRejected() throws Exception {
        yangon = regionRepository.saveAndFlush(new Region("Yangon"));
        hlaing = townshipRepository.saveAndFlush(
                new Township(yangon, "Hlaing", "လှိုင်", "MMR013040"));
        dala = townshipRepository.saveAndFlush(
                new Township(yangon, "Dala", "ဒလ", "MMR013030"));

        farmerA = saveUser("farmer.a@example.com", UserRole.FARMER);
        farmerB = saveUser("farmer.b@example.com", UserRole.FARMER);
        farmerNoProfile = saveUser("farmer.noprofile@example.com", UserRole.FARMER);
        farmerArchived = saveUser("farmer.archived@example.com", UserRole.FARMER);

        profileA = saveProfile(farmerA, FarmerProfileStatus.ACTIVE);
        profileB = saveProfile(farmerB, FarmerProfileStatus.ACTIVE);
        profileArchived = saveProfile(farmerArchived, FarmerProfileStatus.ARCHIVED);

        paddyCrop = Crop.official(yangon.getId(), "Paddy", CropStatus.ACTIVE);
        paddyCrop = cropRepository.save(paddyCrop);

        farmA = new Farm(profileA, hlaing, "Farm A", new BigDecimal("5.000"));
        farmA.setStatus(FarmStatus.ACTIVE);
        farmA = farmRepository.saveAndFlush(farmA);

        farmB = new Farm(profileB, hlaing, "Farm B", new BigDecimal("3.000"));
        farmB.setStatus(FarmStatus.ACTIVE);
        farmB = farmRepository.saveAndFlush(farmB);

        tokenA = bearer(farmerA);
        tokenB = bearer(farmerB);
        tokenNoProfile = bearer(farmerNoProfile);
        tokenArchived = bearer(farmerArchived);

        mockMvc.perform(MockMvcRequestBuilders.post(FARM_CROPS_URL)
                        .header(AUTH, tokenB)
                        .contentType(JSON)
                        .content("{\"farmId\":\"" + farmB.getId() + "\",\"cropId\":\"" + paddyCrop.getId() + "\",\"sownAreaAcres\":\"1.500\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(MockMvcRequestBuilders.get(FARM_CROPS_URL + "/farm/" + farmB.getId())
                        .header(AUTH, tokenA))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Farm not found"));
    }

    @Test
    void farmerAttemptsToGetAnotherFarmersCropIsRejected() throws Exception {
        yangon = regionRepository.saveAndFlush(new Region("Yangon"));
        hlaing = townshipRepository.saveAndFlush(
                new Township(yangon, "Hlaing", "လှိုင်", "MMR013040"));
        dala = townshipRepository.saveAndFlush(
                new Township(yangon, "Dala", "ဒလ", "MMR013030"));

        farmerA = saveUser("farmer.a@example.com", UserRole.FARMER);
        farmerB = saveUser("farmer.b@example.com", UserRole.FARMER);
        farmerNoProfile = saveUser("farmer.noprofile@example.com", UserRole.FARMER);
        farmerArchived = saveUser("farmer.archived@example.com", UserRole.FARMER);

        profileA = saveProfile(farmerA, FarmerProfileStatus.ACTIVE);
        profileB = saveProfile(farmerB, FarmerProfileStatus.ACTIVE);
        profileArchived = saveProfile(farmerArchived, FarmerProfileStatus.ARCHIVED);

        paddyCrop = Crop.official(yangon.getId(), "Paddy", CropStatus.ACTIVE);
        paddyCrop = cropRepository.save(paddyCrop);

        farmA = new Farm(profileA, hlaing, "Farm A", new BigDecimal("5.000"));
        farmA.setStatus(FarmStatus.ACTIVE);
        farmA = farmRepository.saveAndFlush(farmA);

        farmB = new Farm(profileB, hlaing, "Farm B", new BigDecimal("3.000"));
        farmB.setStatus(FarmStatus.ACTIVE);
        farmB = farmRepository.saveAndFlush(farmB);

        tokenA = bearer(farmerA);
        tokenB = bearer(farmerB);
        tokenNoProfile = bearer(farmerNoProfile);
        tokenArchived = bearer(farmerArchived);

        mockMvc.perform(MockMvcRequestBuilders.post(FARM_CROPS_URL)
                        .header(AUTH, tokenB)
                        .contentType(JSON)
                        .content("{\"farmId\":\"" + farmB.getId() + "\",\"cropId\":\"" + paddyCrop.getId() + "\",\"sownAreaAcres\":\"1.500\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(MockMvcRequestBuilders.get(FARM_CROPS_URL + "/" + farmB.getId())
                        .header(AUTH, tokenA))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Farm not found"));
    }

    @Test
    void farmerAttemptsToUpdateAnotherFarmersCropIsRejected() throws Exception {
        yangon = regionRepository.saveAndFlush(new Region("Yangon"));
        hlaing = townshipRepository.saveAndFlush(
                new Township(yangon, "Hlaing", "လှိုင်", "MMR013040"));
        dala = townshipRepository.saveAndFlush(
                new Township(yangon, "Dala", "ဒလ", "MMR013030"));

        farmerA = saveUser("farmer.a@example.com", UserRole.FARMER);
        farmerB = saveUser("farmer.b@example.com", UserRole.FARMER);
        farmerNoProfile = saveUser("farmer.noprofile@example.com", UserRole.FARMER);
        farmerArchived = saveUser("farmer.archived@example.com", UserRole.FARMER);

        profileA = saveProfile(farmerA, FarmerProfileStatus.ACTIVE);
        profileB = saveProfile(farmerB, FarmerProfileStatus.ACTIVE);
        profileArchived = saveProfile(farmerArchived, FarmerProfileStatus.ARCHIVED);

        paddyCrop = Crop.official(yangon.getId(), "Paddy", CropStatus.ACTIVE);
        paddyCrop = cropRepository.save(paddyCrop);

        farmA = new Farm(profileA, hlaing, "Farm A", new BigDecimal("5.000"));
        farmA.setStatus(FarmStatus.ACTIVE);
        farmA = farmRepository.saveAndFlush(farmA);

        farmB = new Farm(profileB, hlaing, "Farm B", new BigDecimal("3.000"));
        farmB.setStatus(FarmStatus.ACTIVE);
        farmB = farmRepository.saveAndFlush(farmB);

        tokenA = bearer(farmerA);
        tokenB = bearer(farmerB);

        mockMvc.perform(MockMvcRequestBuilders.post(FARM_CROPS_URL)
                        .header(AUTH, tokenB)
                        .contentType(JSON)
                        .content("{\"farmId\":\"" + farmB.getId() + "\",\"cropId\":\"" + paddyCrop.getId() + "\",\"sownAreaAcres\":\"1.500\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(MockMvcRequestBuilders.put(FARM_CROPS_URL + "/" + farmB.getId())
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content("{\"sownAreaAcres\":\"3.000\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Farm not found"));
    }

    @Test
    void farmerAttemptsToChangeAnotherFarmersCropStatusIsRejected() throws Exception {
        yangon = regionRepository.saveAndFlush(new Region("Yangon"));
        hlaing = townshipRepository.saveAndFlush(
                new Township(yangon, "Hlaing", "လှိုင်", "MMR013040"));
        dala = townshipRepository.saveAndFlush(
                new Township(yangon, "Dala", "ဒလ", "MMR013030"));

        farmerA = saveUser("farmer.a@example.com", UserRole.FARMER);
        farmerB = saveUser("farmer.b@example.com", UserRole.FARMER);
        farmerNoProfile = saveUser("farmer.noprofile@example.com", UserRole.FARMER);
        farmerArchived = saveUser("farmer.archived@example.com", UserRole.FARMER);

        profileA = saveProfile(farmerA, FarmerProfileStatus.ACTIVE);
        profileB = saveProfile(farmerB, FarmerProfileStatus.ACTIVE);
        profileArchived = saveProfile(farmerArchived, FarmerProfileStatus.ARCHIVED);

        paddyCrop = Crop.official(yangon.getId(), "Paddy", CropStatus.ACTIVE);
        paddyCrop = cropRepository.save(paddyCrop);

        farmA = new Farm(profileA, hlaing, "Farm A", new BigDecimal("5.000"));
        farmA.setStatus(FarmStatus.ACTIVE);
        farmA = farmRepository.saveAndFlush(farmA);

        farmB = new Farm(profileB, hlaing, "Farm B", new BigDecimal("3.000"));
        farmB.setStatus(FarmStatus.ACTIVE);
        farmB = farmRepository.saveAndFlush(farmB);

        tokenA = bearer(farmerA);
        tokenB = bearer(farmerB);

        mockMvc.perform(MockMvcRequestBuilders.post(FARM_CROPS_URL)
                        .header(AUTH, tokenB)
                        .contentType(JSON)
                        .content("{\"farmId\":\"" + farmB.getId() + "\",\"cropId\":\"" + paddyCrop.getId() + "\",\"sownAreaAcres\":\"1.500\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(MockMvcRequestBuilders.patch(FARM_CROPS_URL + "/" + farmB.getId() + "/status")
                        .header(AUTH, tokenA)
                        .param("newStatus", "HARVESTED"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Farm not found"));
    }

    @Test
    void unauthenticatedAccessIsUnauthorized() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get(FARM_CROPS_URL))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON));
        mockMvc.perform(MockMvcRequestBuilders.post(FARM_CROPS_URL)
                        .contentType(JSON)
                        .content("{\"farmId\":\"test\",\"cropId\":\"test\",\"sownAreaAcres\":\"2.500\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void farmerCreatesCropWithValidVariety() throws Exception {
        yangon = regionRepository.saveAndFlush(new Region("Yangon"));
        hlaing = townshipRepository.saveAndFlush(
                new Township(yangon, "Hlaing", "လှိုင်", "MMR013040"));
        dala = townshipRepository.saveAndFlush(
                new Township(yangon, "Dala", "ဒလ", "MMR013030"));

        farmerA = saveUser("farmer.a@example.com", UserRole.FARMER);
        farmerB = saveUser("farmer.b@example.com", UserRole.FARMER);

        profileA = saveProfile(farmerA, FarmerProfileStatus.ACTIVE);
        profileB = saveProfile(farmerB, FarmerProfileStatus.ACTIVE);

        paddyCrop = Crop.official(yangon.getId(), "Paddy", CropStatus.ACTIVE);
        paddyCrop = cropRepository.save(paddyCrop);

        farmA = new Farm(profileA, hlaing, "Farm A", new BigDecimal("5.000"));
        farmA.setStatus(FarmStatus.ACTIVE);
        farmA = farmRepository.saveAndFlush(farmA);

        CropVariety variety = new CropVariety(paddyCrop.getId(), "Local Variety", "A local paddy variety");
        variety.setId(UUID.randomUUID());
        variety.setCreatedAt(java.time.Instant.now());
        variety.setUpdatedAt(java.time.Instant.now());
        variety = cropVarietyRepository.save(variety);

        mockMvc.perform(MockMvcRequestBuilders.post(FARM_CROPS_URL)
                        .header(AUTH, bearer(farmerA))
                        .contentType(JSON)
                        .content("{\"farmId\":\"" + farmA.getId() + "\",\"cropId\":\"" + paddyCrop.getId() + "\",\"cropVarietyId\":\"" + variety.getId() + "\",\"sownAreaAcres\":\"2.500\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cropVarietyId").value(variety.getId().toString()));

        FarmCrop saved = farmCropRepository.findByFarm_IdAndCrop_Id(farmA.getId(), paddyCrop.getId()).get(0);
        assertThat(saved.getCropVarietyId()).isEqualTo(variety.getId());
    }

    @Test
    void farmerCreatesCropOnArchivedProfile() throws Exception {
        yangon = regionRepository.saveAndFlush(new Region("Yangon"));
        hlaing = townshipRepository.saveAndFlush(
                new Township(yangon, "Hlaing", "လှိုင်", "MMR013040"));
        dala = townshipRepository.saveAndFlush(
                new Township(yangon, "Dala", "ဒလ", "MMR013030"));

        farmerA = saveUser("farmer.a@example.com", UserRole.FARMER);
        farmerArchived = saveUser("farmer.archived@example.com", UserRole.FARMER);

        profileA = saveProfile(farmerA, FarmerProfileStatus.ACTIVE);
        profileArchived = saveProfile(farmerArchived, FarmerProfileStatus.ARCHIVED);

        paddyCrop = Crop.official(yangon.getId(), "Paddy", CropStatus.ACTIVE);
        paddyCrop = cropRepository.save(paddyCrop);

        farmA = new Farm(profileA, hlaing, "Farm A", new BigDecimal("5.000"));
        farmA.setStatus(FarmStatus.ACTIVE);
        farmA = farmRepository.saveAndFlush(farmA);

        mockMvc.perform(MockMvcRequestBuilders.post(FARM_CROPS_URL)
                        .header(AUTH, bearer(farmerA))
                        .contentType(JSON)
                        .content("{\"farmId\":\"" + farmA.getId() + "\",\"cropId\":\"" + paddyCrop.getId() + "\",\"sownAreaAcres\":\"1.500\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.farmId").value(farmA.getId().toString()))
                .andExpect(jsonPath("$.sownAreaAcres").value(1.5));

        FarmCrop saved = farmCropRepository.findByFarm_IdAndCrop_Id(farmA.getId(), paddyCrop.getId()).get(0);
        assertThat(saved.getFarm().getId()).isEqualTo(farmA.getId());
    }

    @Test
    void farmerUpdatesFarmCropWithValidVariety() throws Exception {
        yangon = regionRepository.saveAndFlush(new Region("Yangon"));
        hlaing = townshipRepository.saveAndFlush(
                new Township(yangon, "Hlaing", "လှိုင်", "MMR013040"));
        dala = townshipRepository.saveAndFlush(
                new Township(yangon, "Dala", "ဒလ", "MMR013030"));

        farmerA = saveUser("farmer.a@example.com", UserRole.FARMER);
        profileA = saveProfile(farmerA, FarmerProfileStatus.ACTIVE);

        paddyCrop = Crop.official(yangon.getId(), "Paddy", CropStatus.ACTIVE);
        paddyCrop = cropRepository.save(paddyCrop);

        farmA = new Farm(profileA, hlaing, "Farm A", new BigDecimal("5.000"));
        farmA.setStatus(FarmStatus.ACTIVE);
        farmA = farmRepository.saveAndFlush(farmA);

        CropVariety variety = new CropVariety(paddyCrop.getId(), "Local Variety", "A local paddy variety");
        variety.setId(UUID.randomUUID());
        variety.setCreatedAt(java.time.Instant.now());
        variety.setUpdatedAt(java.time.Instant.now());
        variety = cropVarietyRepository.save(variety);

        mockMvc.perform(MockMvcRequestBuilders.post(FARM_CROPS_URL)
                        .header(AUTH, bearer(farmerA))
                        .contentType(JSON)
                        .content("{\"farmId\":\"" + farmA.getId() + "\",\"cropId\":\"" + paddyCrop.getId() + "\",\"sownAreaAcres\":\"2.500\"}"))
                .andExpect(status().isCreated());

        FarmCrop created = farmCropRepository.findByFarm_IdAndCrop_Id(farmA.getId(), paddyCrop.getId()).get(0);
        assertThat(created.getCropVarietyId()).isNull();

        mockMvc.perform(MockMvcRequestBuilders.put(FARM_CROPS_URL + "/" + created.getId())
                        .header(AUTH, bearer(farmerA))
                        .contentType(JSON)
                        .content("{\"cropVarietyId\":\"" + variety.getId() + "\",\"sownAreaAcres\":\"3.000\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cropVarietyId").value(variety.getId().toString()))
                .andExpect(jsonPath("$.sownAreaAcres").value(3.0));

        FarmCrop saved = farmCropRepository.findById(created.getId()).get();
        assertThat(saved.getCropVarietyId()).isEqualTo(variety.getId());
        assertThat(saved.getSownAreaAcres()).isEqualByComparingTo(new BigDecimal("3.000"));
    }

    @Test
    void farmerUpdatesFarmCropWithVarietyFromAnotherCropIsRejected() throws Exception {
        yangon = regionRepository.saveAndFlush(new Region("Yangon"));
        hlaing = townshipRepository.saveAndFlush(
                new Township(yangon, "Hlaing", "လှိုင်", "MMR013040"));
        dala = townshipRepository.saveAndFlush(
                new Township(yangon, "Dala", "ဒလ", "MMR013030"));

        farmerA = saveUser("farmer.a@example.com", UserRole.FARMER);
        profileA = saveProfile(farmerA, FarmerProfileStatus.ACTIVE);

        paddyCrop = Crop.official(yangon.getId(), "Paddy", CropStatus.ACTIVE);
        paddyCrop = cropRepository.save(paddyCrop);
        wheatCrop = Crop.official(yangon.getId(), "Wheat", CropStatus.ACTIVE);
        wheatCrop = cropRepository.save(wheatCrop);

        farmA = new Farm(profileA, hlaing, "Farm A", new BigDecimal("5.000"));
        farmA.setStatus(FarmStatus.ACTIVE);
        farmA = farmRepository.saveAndFlush(farmA);

        CropVariety wheatVariety = new CropVariety(wheatCrop.getId(), "Wheat Variety", "A wheat variety");
        wheatVariety.setId(UUID.randomUUID());
        wheatVariety.setCreatedAt(java.time.Instant.now());
        wheatVariety.setUpdatedAt(java.time.Instant.now());
        wheatVariety = cropVarietyRepository.save(wheatVariety);

        mockMvc.perform(MockMvcRequestBuilders.post(FARM_CROPS_URL)
                        .header(AUTH, bearer(farmerA))
                        .contentType(JSON)
                        .content("{\"farmId\":\"" + farmA.getId() + "\",\"cropId\":\"" + paddyCrop.getId() + "\",\"sownAreaAcres\":\"2.500\"}"))
                .andExpect(status().isCreated());

        FarmCrop created = farmCropRepository.findByFarm_IdAndCrop_Id(farmA.getId(), paddyCrop.getId()).get(0);

        mockMvc.perform(MockMvcRequestBuilders.put(FARM_CROPS_URL + "/" + created.getId())
                        .header(AUTH, bearer(farmerA))
                        .contentType(JSON)
                        .content("{\"cropVarietyId\":\"" + wheatVariety.getId() + "\",\"sownAreaAcres\":\"3.000\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Crop variety mismatch"));

        FarmCrop saved = farmCropRepository.findById(created.getId()).get();
        assertThat(saved.getCropVarietyId()).isNull();
    }

    @Test
    void farmerUpdatesFarmCropPreservesVarietyWhenOmitted() throws Exception {
        yangon = regionRepository.saveAndFlush(new Region("Yangon"));
        hlaing = townshipRepository.saveAndFlush(
                new Township(yangon, "Hlaing", "လှိုင်", "MMR013040"));
        dala = townshipRepository.saveAndFlush(
                new Township(yangon, "Dala", "ဒလ", "MMR013030"));

        farmerA = saveUser("farmer.a@example.com", UserRole.FARMER);
        profileA = saveProfile(farmerA, FarmerProfileStatus.ACTIVE);

        paddyCrop = Crop.official(yangon.getId(), "Paddy", CropStatus.ACTIVE);
        paddyCrop = cropRepository.save(paddyCrop);

        farmA = new Farm(profileA, hlaing, "Farm A", new BigDecimal("5.000"));
        farmA.setStatus(FarmStatus.ACTIVE);
        farmA = farmRepository.saveAndFlush(farmA);

        CropVariety variety = new CropVariety(paddyCrop.getId(), "Local Variety", "A local paddy variety");
        variety.setId(UUID.randomUUID());
        variety.setCreatedAt(java.time.Instant.now());
        variety.setUpdatedAt(java.time.Instant.now());
        variety = cropVarietyRepository.save(variety);

        mockMvc.perform(MockMvcRequestBuilders.post(FARM_CROPS_URL)
                        .header(AUTH, bearer(farmerA))
                        .contentType(JSON)
                        .content("{\"farmId\":\"" + farmA.getId() + "\",\"cropId\":\"" + paddyCrop.getId() + "\",\"cropVarietyId\":\"" + variety.getId() + "\",\"sownAreaAcres\":\"2.500\"}"))
                .andExpect(status().isCreated());

        FarmCrop created = farmCropRepository.findByFarm_IdAndCrop_Id(farmA.getId(), paddyCrop.getId()).get(0);
        assertThat(created.getCropVarietyId()).isEqualTo(variety.getId());

        mockMvc.perform(MockMvcRequestBuilders.put(FARM_CROPS_URL + "/" + created.getId())
                        .header(AUTH, bearer(farmerA))
                        .contentType(JSON)
                        .content("{\"sownAreaAcres\":\"3.500\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cropVarietyId").value(variety.getId().toString()))
                .andExpect(jsonPath("$.sownAreaAcres").value(3.5));

        FarmCrop saved = farmCropRepository.findById(created.getId()).get();
        assertThat(saved.getCropVarietyId()).isEqualTo(variety.getId());
        assertThat(saved.getSownAreaAcres()).isEqualByComparingTo(new BigDecimal("3.500"));
    }

    private User saveUser(String email, UserRole role) {
        return userRepository.saveAndFlush(
                new User(email, passwordEncoder.encode("secret123"), role));
    }

    private FarmerProfile saveProfile(User user, FarmerProfileStatus status) {
        FarmerProfile profile = new FarmerProfile(user);
        profile.setStatus(status);
        return farmerProfileRepository.saveAndFlush(profile);
    }

    private String bearer(User user) {
        return "Bearer " + jwtService.generateAccessToken(user);
    }

    private void cleanUp() {
        farmCropRepository.deleteAll();
        farmRepository.deleteAll();
        farmerProfileRepository.deleteAll();
        townshipRepository.deleteAll();
        regionRepository.deleteAll();
        userRepository.deleteAll();
    }
}