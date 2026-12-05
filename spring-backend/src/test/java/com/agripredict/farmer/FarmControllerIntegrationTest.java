package com.agripredict.farmer;

import com.agripredict.auth.security.JwtService;
import com.agripredict.farmer.entity.Farm;
import com.agripredict.farmer.entity.FarmStatus;
import com.agripredict.farmer.entity.FarmerProfile;
import com.agripredict.farmer.entity.FarmerProfileStatus;
import com.agripredict.farmer.repository.FarmRepository;
import com.agripredict.farmer.repository.FarmerProfileRepository;
import com.agripredict.location.entity.Region;
import com.agripredict.location.entity.Township;
import com.agripredict.location.entity.TownshipStatus;
import com.agripredict.location.repository.RegionRepository;
import com.agripredict.location.repository.TownshipRepository;
import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import com.agripredict.user.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FarmControllerIntegrationTest {

    private static final String FARMS_URL = "/api/v1/farms";
    private static final String AUTH = HttpHeaders.AUTHORIZATION;
    private static final MediaType JSON = MediaType.APPLICATION_JSON;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FarmerProfileRepository farmerProfileRepository;

    @Autowired
    private RegionRepository regionRepository;

    @Autowired
    private TownshipRepository townshipRepository;

    @Autowired
    private FarmRepository farmRepository;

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
    private User admin;

    private FarmerProfile profileA;
    private FarmerProfile profileB;
    private FarmerProfile profileArchived;

    private String tokenA;
    private String tokenB;
    private String tokenNoProfile;
    private String tokenArchived;
    private String adminToken;

    @BeforeEach
    void setUp() {
        cleanUp();

        yangon = regionRepository.saveAndFlush(new Region("Yangon"));
        hlaing = townshipRepository.saveAndFlush(
                new Township(yangon, "Hlaing", "လှိုင်", "MMR013040"));
        Township inactive = new Township(yangon, "Dala", "ဒလ", "MMR013030");
        inactive.setStatus(TownshipStatus.INACTIVE);
        dala = townshipRepository.saveAndFlush(inactive);

        farmerA = saveUser("farmer.a@example.com", UserRole.FARMER);
        farmerB = saveUser("farmer.b@example.com", UserRole.FARMER);
        farmerNoProfile = saveUser("farmer.noprofile@example.com", UserRole.FARMER);
        farmerArchived = saveUser("farmer.archived@example.com", UserRole.FARMER);
        admin = saveUser("admin@example.com", UserRole.ADMIN);

        profileA = saveProfile(farmerA, FarmerProfileStatus.ACTIVE);
        profileB = saveProfile(farmerB, FarmerProfileStatus.ACTIVE);
        profileArchived = saveProfile(farmerArchived, FarmerProfileStatus.ARCHIVED);

        tokenA = bearer(farmerA);
        tokenB = bearer(farmerB);
        tokenNoProfile = bearer(farmerNoProfile);
        tokenArchived = bearer(farmerArchived);
        adminToken = bearer(admin);
    }

    @AfterEach
    void tearDown() {
        cleanUp();
    }

    @Test
    void farmerCreatesFarm() throws Exception {
        MvcResult result = create(tokenA, farmBody("Home Farm", hlaing.getId(), "5.500",
                "16.8409000", "96.1735000"))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(JSON))
                .andExpect(header().exists(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Home Farm"))
                .andExpect(jsonPath("$.areaAcres").value(5.5))
                .andExpect(jsonPath("$.latitude").value(16.8409000))
                .andExpect(jsonPath("$.longitude").value(96.1735000))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.townshipId").value(hlaing.getId().toString()))
                .andExpect(jsonPath("$.townshipName").value("Hlaing"))
                .andExpect(jsonPath("$.townshipNameMm").value("လှိုင်"))
                .andExpect(jsonPath("$.regionId").value(yangon.getId().toString()))
                .andExpect(jsonPath("$.regionName").value("Yangon"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty())
                .andExpect(jsonPath("$.farmerId").doesNotExist())
                .andExpect(jsonPath("$.farmer").doesNotExist())
                .andReturn();

        String farmId = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        String location = result.getResponse().getHeader(HttpHeaders.LOCATION);
        assertThat(location).isEqualTo(FARMS_URL + "/" + farmId);
    }

    @Test
    void createIgnoresClientSuppliedOwnerIdAndStatus() throws Exception {
        UUID suppliedFarmId = UUID.randomUUID();
        MvcResult result = create(tokenA, """
                {"id":"%s","farmerId":"%s","ownerId":"%s","status":"ARCHIVED",
                 "name":"Home Farm","townshipId":"%s","areaAcres":5.5}
                """.formatted(suppliedFarmId, profileB.getId(), profileB.getId(),
                hlaing.getId()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.id").value(org.hamcrest.Matchers.not(
                        suppliedFarmId.toString())))
                .andExpect(jsonPath("$.farmerId").doesNotExist())
                .andReturn();

        UUID farmId = UUID.fromString(
                JsonPath.read(result.getResponse().getContentAsString(), "$.id"));
        Farm saved = farmRepository.findById(farmId).orElseThrow();
        assertThat(saved.getStatus()).isEqualTo(FarmStatus.ACTIVE);
        assertThat(farmRepository.findByIdAndFarmerId(farmId, profileA.getId())).isPresent();
        assertThat(farmRepository.findByIdAndFarmerId(farmId, profileB.getId())).isEmpty();
    }

    @Test
    void createWithoutProfileReturnsNotFound() throws Exception {
        create(tokenNoProfile, farmBody("Home Farm", hlaing.getId(), "5.500", null, null))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Farmer profile not found"));
    }

    @Test
    void createWithInactiveProfileReturnsConflict() throws Exception {
        create(tokenArchived, farmBody("Home Farm", hlaing.getId(), "5.500", null, null))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Farmer profile is not active"));
    }

    @Test
    void createWithUnknownTownshipReturnsNotFound() throws Exception {
        create(tokenA, farmBody("Home Farm", UUID.randomUUID(), "5.500", null, null))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Township not found"));
    }

    @Test
    void createWithInactiveTownshipReturnsConflict() throws Exception {
        create(tokenA, farmBody("Home Farm", dala.getId(), "5.500", null, null))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Township not active"));
    }

    @Test
    void createRejectsBlankNameAndNonPositiveArea() throws Exception {
        create(tokenA, farmBody("", hlaing.getId(), "0", null, null))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.areaAcres").exists());
    }

    @Test
    void createRejectsUnpairedGps() throws Exception {
        create(tokenA, farmBody("Home Farm", hlaing.getId(), "5.500", "16.84", null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors").exists());
    }

    @Test
    void createRejectsOutOfRangeGps() throws Exception {
        create(tokenA, farmBody("Home Farm", hlaing.getId(), "5.500", "91.0", "96.0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.latitude").exists());
    }

    @Test
    void listReturnsOnlyOwnActiveFarmsByDefault() throws Exception {
        Farm active = saveFarm(profileA, hlaing, "Active", "5.000", FarmStatus.ACTIVE);
        saveFarm(profileA, hlaing, "Archived", "2.000", FarmStatus.ARCHIVED);
        saveFarm(profileB, hlaing, "Other", "3.000", FarmStatus.ACTIVE);

        mockMvc.perform(get(FARMS_URL).header(AUTH, tokenA))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(active.getId().toString()))
                .andExpect(jsonPath("$[0].name").value("Active"));
    }

    @Test
    void listArchivedReturnsOnlyArchivedOwnFarms() throws Exception {
        saveFarm(profileA, hlaing, "Active", "5.000", FarmStatus.ACTIVE);
        Farm archived = saveFarm(profileA, hlaing, "Archived", "2.000", FarmStatus.ARCHIVED);
        saveFarm(profileB, hlaing, "OtherArchived", "3.000", FarmStatus.ARCHIVED);

        mockMvc.perform(get(FARMS_URL).param("status", "ARCHIVED").header(AUTH, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(archived.getId().toString()))
                .andExpect(jsonPath("$[0].status").value("ARCHIVED"));
    }

    @Test
    void listReturnsFarmsNewestFirst() throws Exception {
        Farm older = saveFarm(profileA, hlaing, "Older", "1.000", FarmStatus.ACTIVE);
        Thread.sleep(20);
        Farm newer = saveFarm(profileA, hlaing, "Newer", "1.000", FarmStatus.ACTIVE);

        mockMvc.perform(get(FARMS_URL).header(AUTH, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(newer.getId().toString()))
                .andExpect(jsonPath("$[1].id").value(older.getId().toString()));
    }

    @Test
    void listRejectsInvalidStatus() throws Exception {
        mockMvc.perform(get(FARMS_URL).param("status", "BOGUS").header(AUTH, tokenA))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Bad request"));
    }

    @Test
    void detailReturnsOwnFarm() throws Exception {
        Farm farm = saveFarm(profileA, hlaing, "Home Farm", "5.000", FarmStatus.ACTIVE);

        mockMvc.perform(get(FARMS_URL + "/" + farm.getId()).header(AUTH, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(farm.getId().toString()))
                .andExpect(jsonPath("$.name").value("Home Farm"));
    }

    @Test
    void detailReturnsNotFoundForOtherOwner() throws Exception {
        Farm farm = saveFarm(profileA, hlaing, "Home Farm", "5.000", FarmStatus.ACTIVE);

        mockMvc.perform(get(FARMS_URL + "/" + farm.getId()).header(AUTH, tokenB))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Farm not found"));
    }

    @Test
    void detailReturnsNotFoundForUnknownFarm() throws Exception {
        mockMvc.perform(get(FARMS_URL + "/" + UUID.randomUUID()).header(AUTH, tokenA))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Farm not found"));
    }

    @Test
    void detailRejectsInvalidUuid() throws Exception {
        mockMvc.perform(get(FARMS_URL + "/not-a-uuid").header(AUTH, tokenA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad request"));
    }

    @Test
    void archivedFarmIsViewableByOwner() throws Exception {
        Farm farm = saveFarm(profileA, hlaing, "Old Farm", "5.000", FarmStatus.ARCHIVED);

        mockMvc.perform(get(FARMS_URL + "/" + farm.getId()).header(AUTH, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ARCHIVED"));
    }

    @Test
    void updateReplacesEditableFieldsAndPreservesImmutableFields() throws Exception {
        Farm farm = saveFarm(profileA, hlaing, "Old Name", "5.000", FarmStatus.ACTIVE);
        Instant createdAt = farmRepository.findById(farm.getId()).orElseThrow().getCreatedAt();

        mockMvc.perform(put(FARMS_URL + "/" + farm.getId())
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content(farmBody("New Name", hlaing.getId(), "9.250",
                                "16.0000000", "96.0000000")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(farm.getId().toString()))
                .andExpect(jsonPath("$.name").value("New Name"))
                .andExpect(jsonPath("$.areaAcres").value(9.25))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        Farm updated = farmRepository.findById(farm.getId()).orElseThrow();
        assertThat(updated.getName()).isEqualTo("New Name");
        assertThat(updated.getAreaAcres()).isEqualByComparingTo("9.250");
        assertThat(updated.getStatus()).isEqualTo(FarmStatus.ACTIVE);
        assertThat(updated.getCreatedAt()).isEqualTo(createdAt);
        assertThat(farmRepository.findByIdAndFarmerId(farm.getId(), profileA.getId()))
                .isPresent();
    }

    @Test
    void updateArchivedFarmReturnsConflict() throws Exception {
        Farm farm = saveFarm(profileA, hlaing, "Old Farm", "5.000", FarmStatus.ARCHIVED);

        mockMvc.perform(put(FARMS_URL + "/" + farm.getId())
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content(farmBody("New Name", hlaing.getId(), "9.250", null, null)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Farm is archived"));
    }

    @Test
    void updateWithInactiveProfileReturnsConflict() throws Exception {
        Farm farm = saveFarm(profileArchived, hlaing, "Old Farm", "5.000", FarmStatus.ACTIVE);

        mockMvc.perform(put(FARMS_URL + "/" + farm.getId())
                        .header(AUTH, tokenArchived)
                        .contentType(JSON)
                        .content(farmBody("New Name", hlaing.getId(), "9.250", null, null)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Farmer profile is not active"));
    }

    @Test
    void updateWithInactiveTownshipReturnsConflict() throws Exception {
        Farm farm = saveFarm(profileA, hlaing, "Old Farm", "5.000", FarmStatus.ACTIVE);

        mockMvc.perform(put(FARMS_URL + "/" + farm.getId())
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content(farmBody("New Name", dala.getId(), "9.250", null, null)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Township not active"));
    }

    @Test
    void updateOtherOwnerFarmReturnsNotFound() throws Exception {
        Farm farm = saveFarm(profileA, hlaing, "Home Farm", "5.000", FarmStatus.ACTIVE);

        mockMvc.perform(put(FARMS_URL + "/" + farm.getId())
                        .header(AUTH, tokenB)
                        .contentType(JSON)
                        .content(farmBody("Hijacked", hlaing.getId(), "9.250", null, null)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Farm not found"));
    }

    @Test
    void deleteArchivesFarmWithoutPhysicalDeletion() throws Exception {
        Farm farm = saveFarm(profileA, hlaing, "Home Farm", "5.000", FarmStatus.ACTIVE);

        mockMvc.perform(delete(FARMS_URL + "/" + farm.getId()).header(AUTH, tokenA))
                .andExpect(status().isNoContent());

        Farm archived = farmRepository.findById(farm.getId()).orElseThrow();
        assertThat(archived.getStatus()).isEqualTo(FarmStatus.ARCHIVED);
        assertThat(farmRepository.count()).isEqualTo(1);
    }

    @Test
    void deleteIsIdempotentForAlreadyArchivedFarm() throws Exception {
        Farm farm = saveFarm(profileA, hlaing, "Home Farm", "5.000", FarmStatus.ARCHIVED);

        mockMvc.perform(delete(FARMS_URL + "/" + farm.getId()).header(AUTH, tokenA))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete(FARMS_URL + "/" + farm.getId()).header(AUTH, tokenA))
                .andExpect(status().isNoContent());

        assertThat(farmRepository.findById(farm.getId()).orElseThrow().getStatus())
                .isEqualTo(FarmStatus.ARCHIVED);
        assertThat(farmRepository.count()).isEqualTo(1);
    }

    @Test
    void deleteOtherOwnerFarmReturnsNotFound() throws Exception {
        Farm farm = saveFarm(profileA, hlaing, "Home Farm", "5.000", FarmStatus.ACTIVE);

        mockMvc.perform(delete(FARMS_URL + "/" + farm.getId()).header(AUTH, tokenB))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Farm not found"));
    }

    @Test
    void archiveDoesNotRequireActiveProfile() throws Exception {
        Farm farm = saveFarm(profileArchived, hlaing, "Home Farm", "5.000", FarmStatus.ACTIVE);

        mockMvc.perform(delete(FARMS_URL + "/" + farm.getId()).header(AUTH, tokenArchived))
                .andExpect(status().isNoContent());

        assertThat(farmRepository.findById(farm.getId()).orElseThrow().getStatus())
                .isEqualTo(FarmStatus.ARCHIVED);
    }

    @Test
    void archivedProfileCanReadExistingFarms() throws Exception {
        Farm farm = saveFarm(profileArchived, hlaing, "Home Farm", "5.000", FarmStatus.ACTIVE);

        mockMvc.perform(get(FARMS_URL).header(AUTH, tokenArchived))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get(FARMS_URL + "/" + farm.getId()).header(AUTH, tokenArchived))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(farm.getId().toString()));
    }

    @Test
    void adminIsForbiddenOnAllFarmEndpoints() throws Exception {
        Farm farm = saveFarm(profileA, hlaing, "Home Farm", "5.000", FarmStatus.ACTIVE);
        String body = farmBody("Admin Farm", hlaing.getId(), "5.000", null, null);

        mockMvc.perform(get(FARMS_URL).header(AUTH, adminToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Forbidden"));
        mockMvc.perform(post(FARMS_URL).header(AUTH, adminToken)
                        .contentType(JSON).content(body))
                .andExpect(status().isForbidden());
        mockMvc.perform(get(FARMS_URL + "/" + farm.getId()).header(AUTH, adminToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(put(FARMS_URL + "/" + farm.getId()).header(AUTH, adminToken)
                        .contentType(JSON).content(body))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete(FARMS_URL + "/" + farm.getId()).header(AUTH, adminToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticatedRequestsAreUnauthorized() throws Exception {
        mockMvc.perform(get(FARMS_URL))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON));
        mockMvc.perform(post(FARMS_URL).contentType(JSON)
                        .content(farmBody("Home Farm", hlaing.getId(), "5.000", null, null)))
                .andExpect(status().isUnauthorized());
    }

    private ResultActions create(String token, String body) throws Exception {
        return mockMvc.perform(post(FARMS_URL)
                .header(AUTH, token)
                .contentType(JSON)
                .content(body));
    }

    private String farmBody(
            String name, UUID townshipId, String areaAcres, String latitude, String longitude) {
        StringBuilder json = new StringBuilder()
                .append("{\"name\":\"").append(name).append("\",")
                .append("\"townshipId\":\"").append(townshipId).append("\",")
                .append("\"areaAcres\":").append(areaAcres);
        if (latitude != null) {
            json.append(",\"latitude\":").append(latitude);
        }
        if (longitude != null) {
            json.append(",\"longitude\":").append(longitude);
        }
        return json.append('}').toString();
    }

    private Farm saveFarm(
            FarmerProfile owner, Township township, String name, String area, FarmStatus status) {
        Farm farm = new Farm(owner, township, name, new BigDecimal(area));
        farm.setStatus(status);
        return farmRepository.saveAndFlush(farm);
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
        farmRepository.deleteAll();
        farmerProfileRepository.deleteAll();
        townshipRepository.deleteAll();
        regionRepository.deleteAll();
        userRepository.deleteAll();
    }
}
