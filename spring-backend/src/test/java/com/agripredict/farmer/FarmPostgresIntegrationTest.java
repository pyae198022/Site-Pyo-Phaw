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
import com.agripredict.support.PostgresTestGuardInitializer;
import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import com.agripredict.user.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Real PostgreSQL integration tests for the Farm API.
 *
 * <p>The dedicated test datasource is verified by
 * {@link PostgresTestGuardInitializer} before Flyway runs and again inside the
 * Flyway migration strategy. Test fixtures are prefixed and cleaned up with
 * targeted statements; V11/V14 reference data is never deleted.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("postgres-test")
@ContextConfiguration(initializers = PostgresTestGuardInitializer.class)
@Import(FarmPostgresIntegrationTest.FlywayGuardConfig.class)
class FarmPostgresIntegrationTest {

    private static final String FARMS_URL = "/api/v1/farms";
    private static final String AUTH = HttpHeaders.AUTHORIZATION;
    private static final MediaType JSON = MediaType.APPLICATION_JSON;

    private static final String EMAIL_PREFIX = "pgtest.";
    private static final String REGION_PREFIX = "PGTEST Region ";
    private static final String TOWNSHIP_NAME_PREFIX = "PGTEST Township ";
    private static final String PCODE_PREFIX = "PGTEST-";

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

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Region testRegion;
    private Township activeTownship;
    private Township inactiveTownship;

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

        String suffix = UUID.randomUUID().toString().substring(0, 8);

        testRegion = regionRepository.saveAndFlush(new Region(REGION_PREFIX + suffix));

        activeTownship = townshipRepository.saveAndFlush(new Township(
                testRegion,
                TOWNSHIP_NAME_PREFIX + "Active " + suffix,
                "စမ်းသပ်",
                PCODE_PREFIX + "A-" + suffix));

        inactiveTownship = new Township(
                testRegion,
                TOWNSHIP_NAME_PREFIX + "Inactive " + suffix,
                "စမ်းသပ်",
                PCODE_PREFIX + "I-" + suffix);
        inactiveTownship.setStatus(TownshipStatus.INACTIVE);
        inactiveTownship = townshipRepository.saveAndFlush(inactiveTownship);

        farmerA = saveUser(EMAIL_PREFIX + "a." + suffix + "@example.com", UserRole.FARMER);
        farmerB = saveUser(EMAIL_PREFIX + "b." + suffix + "@example.com", UserRole.FARMER);
        farmerNoProfile = saveUser(EMAIL_PREFIX + "np." + suffix + "@example.com", UserRole.FARMER);
        farmerArchived = saveUser(EMAIL_PREFIX + "ar." + suffix + "@example.com", UserRole.FARMER);
        admin = saveUser(EMAIL_PREFIX + "admin." + suffix + "@example.com", UserRole.ADMIN);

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

    // ------------------------------------------------------------------
    // Flyway / reference data
    // ------------------------------------------------------------------

    @Test
    void flywaySeedDataIsPresent() {
        long seededTownships = townshipRepository.findAll().stream()
                .filter(township -> township.getSourcePcode().startsWith("MMR"))
                .count();
        assertThat(seededTownships).isEqualTo(356L);

        long seededRegions = regionRepository.findAll().stream()
                .filter(region -> !region.getName().startsWith(REGION_PREFIX))
                .count();
        assertThat(seededRegions).isEqualTo(15L);

        Set<String> regionNames = regionRepository.findAll().stream()
                .map(Region::getName)
                .collect(Collectors.toSet());
        assertThat(regionNames).contains(
                "Ayeyarwady", "Bago", "Chin", "Kachin", "Kayah", "Kayin",
                "Magway", "Mandalay", "Mon", "Nay Pyi Taw", "Rakhine",
                "Sagaing", "Shan", "Tanintharyi", "Yangon");
    }

    // ------------------------------------------------------------------
    // Authentication / authorization
    // ------------------------------------------------------------------

    @Test
    void unauthenticatedRequestsAreUnauthorized() throws Exception {
        mockMvc.perform(get(FARMS_URL))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON));

        mockMvc.perform(post(FARMS_URL)
                        .contentType(JSON)
                        .content(farmBody("PGTEST Farm", activeTownship.getId(), "5.000", null, null)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminIsForbiddenOnAllFarmEndpoints() throws Exception {
        Farm farm = saveFarm(profileA, activeTownship, "PGTEST Admin Target", "5.000",
                FarmStatus.ACTIVE);
        String body = farmBody("PGTEST Admin Farm", activeTownship.getId(), "5.000", null, null);

        mockMvc.perform(get(FARMS_URL).header(AUTH, adminToken))
                .andExpect(status().isForbidden());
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

    // ------------------------------------------------------------------
    // Create
    // ------------------------------------------------------------------

    @Test
    void farmerCreatesFarm() throws Exception {
        MvcResult result = create(tokenA, farmBody("PGTEST Home Farm", activeTownship.getId(),
                "5.500", "16.8409000", "96.1735000"))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(JSON))
                .andExpect(header().exists(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("PGTEST Home Farm"))
                .andExpect(jsonPath("$.areaAcres").value(5.5))
                .andExpect(jsonPath("$.latitude").value(16.8409000))
                .andExpect(jsonPath("$.longitude").value(96.1735000))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.townshipId").value(activeTownship.getId().toString()))
                .andExpect(jsonPath("$.townshipName").value(activeTownship.getName()))
                .andExpect(jsonPath("$.townshipNameMm").value("စမ်းသပ်"))
                .andExpect(jsonPath("$.regionId").value(testRegion.getId().toString()))
                .andExpect(jsonPath("$.regionName").value(testRegion.getName()))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty())
                .andExpect(jsonPath("$.farmerId").doesNotExist())
                .andExpect(jsonPath("$.farmer").doesNotExist())
                .andReturn();

        String farmId = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        assertThat(result.getResponse().getHeader(HttpHeaders.LOCATION))
                .isEqualTo(FARMS_URL + "/" + farmId);

        Farm saved = farmRepository.findById(UUID.fromString(farmId)).orElseThrow();
        assertThat(saved.getFarmer().getId()).isEqualTo(profileA.getId());
        assertThat(saved.getTownship().getId()).isEqualTo(activeTownship.getId());
    }

    @Test
    void createDerivesOwnerFromJwtAndIgnoresClientSuppliedFields() throws Exception {
        UUID suppliedId = UUID.randomUUID();
        MvcResult result = create(tokenA, """
                {"id":"%s","farmerId":"%s","ownerId":"%s","status":"ARCHIVED",
                 "name":"PGTEST Client Fields","townshipId":"%s","areaAcres":5.5}
                """.formatted(suppliedId, profileB.getId(), profileB.getId(),
                activeTownship.getId()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.id").value(org.hamcrest.Matchers.not(
                        suppliedId.toString())))
                .andExpect(jsonPath("$.farmerId").doesNotExist())
                .andReturn();

        UUID farmId = UUID.fromString(
                JsonPath.read(result.getResponse().getContentAsString(), "$.id"));
        Farm saved = farmRepository.findById(farmId).orElseThrow();
        assertThat(saved.getStatus()).isEqualTo(FarmStatus.ACTIVE);
        assertThat(saved.getFarmer().getId()).isEqualTo(profileA.getId());
    }

    @Test
    void createWithoutProfileReturnsNotFound() throws Exception {
        create(tokenNoProfile, farmBody("PGTEST Farm", activeTownship.getId(), "5.000", null, null))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Farmer profile not found"));
    }

    @Test
    void createWithInactiveProfileReturnsConflict() throws Exception {
        create(tokenArchived, farmBody("PGTEST Farm", activeTownship.getId(), "5.000", null, null))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Farmer profile is not active"));
    }

    @Test
    void createWithUnknownTownshipReturnsNotFound() throws Exception {
        create(tokenA, farmBody("PGTEST Farm", UUID.randomUUID(), "5.000", null, null))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Township not found"));
    }

    @Test
    void createWithInactiveTownshipReturnsConflict() throws Exception {
        create(tokenA, farmBody("PGTEST Farm", inactiveTownship.getId(), "5.000", null, null))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Township not active"));
    }

    // ------------------------------------------------------------------
    // Validation
    // ------------------------------------------------------------------

    @Test
    void createRejectsBlankName() throws Exception {
        create(tokenA, farmBody("", activeTownship.getId(), "5.000", null, null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void createRejectsNameLongerThan150Characters() throws Exception {
        create(tokenA, farmBody("x".repeat(151), activeTownship.getId(), "5.000", null, null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void createRejectsZeroOrNegativeArea() throws Exception {
        create(tokenA, farmBody("PGTEST Farm", activeTownship.getId(), "0", null, null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.areaAcres").exists());

        create(tokenA, farmBody("PGTEST Farm", activeTownship.getId(), "-1", null, null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.areaAcres").exists());
    }

    @Test
    void createRejectsAreaExceedingNumericPrecision() throws Exception {
        create(tokenA, farmBody("PGTEST Farm", activeTownship.getId(), "1234567890.123", null, null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.areaAcres").exists());
    }

    @Test
    void createRejectsUnpairedGps() throws Exception {
        create(tokenA, farmBody("PGTEST Farm", activeTownship.getId(), "5.000", "16.84", null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").exists());

        create(tokenA, farmBody("PGTEST Farm", activeTownship.getId(), "5.000", null, "96.17"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").exists());
    }

    @Test
    void createRejectsOutOfRangeGps() throws Exception {
        create(tokenA, farmBody("PGTEST Farm", activeTownship.getId(), "5.000", "91.0", "96.0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.latitude").exists());

        create(tokenA, farmBody("PGTEST Farm", activeTownship.getId(), "5.000", "16.0", "181.0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.longitude").exists());
    }

    // ------------------------------------------------------------------
    // Listing
    // ------------------------------------------------------------------

    @Test
    void listReturnsOnlyOwnActiveFarmsByDefault() throws Exception {
        Farm active = saveFarm(profileA, activeTownship, "PGTEST Active", "5.000",
                FarmStatus.ACTIVE);
        saveFarm(profileA, activeTownship, "PGTEST Archived", "2.000", FarmStatus.ARCHIVED);
        saveFarm(profileB, activeTownship, "PGTEST Other", "3.000", FarmStatus.ACTIVE);

        mockMvc.perform(get(FARMS_URL).header(AUTH, tokenA))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(active.getId().toString()))
                .andExpect(jsonPath("$[0].name").value("PGTEST Active"));
    }

    @Test
    void listArchivedReturnsOnlyArchivedOwnFarms() throws Exception {
        saveFarm(profileA, activeTownship, "PGTEST Active", "5.000", FarmStatus.ACTIVE);
        Farm archived = saveFarm(profileA, activeTownship, "PGTEST Archived", "2.000",
                FarmStatus.ARCHIVED);
        saveFarm(profileB, activeTownship, "PGTEST Other Archived", "3.000",
                FarmStatus.ARCHIVED);

        mockMvc.perform(get(FARMS_URL).param("status", "ARCHIVED").header(AUTH, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(archived.getId().toString()))
                .andExpect(jsonPath("$[0].status").value("ARCHIVED"));
    }

    @Test
    void listReturnsFarmsNewestFirst() throws Exception {
        Farm older = saveFarm(profileA, activeTownship, "PGTEST Older", "1.000",
                FarmStatus.ACTIVE);
        Thread.sleep(50);
        Farm newer = saveFarm(profileA, activeTownship, "PGTEST Newer", "1.000",
                FarmStatus.ACTIVE);

        mockMvc.perform(get(FARMS_URL).header(AUTH, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(newer.getId().toString()))
                .andExpect(jsonPath("$[1].id").value(older.getId().toString()));
    }

    // ------------------------------------------------------------------
    // Detail
    // ------------------------------------------------------------------

    @Test
    void ownerCanViewOwnFarm() throws Exception {
        Farm farm = saveFarm(profileA, activeTownship, "PGTEST Home Farm", "5.000",
                FarmStatus.ACTIVE);

        mockMvc.perform(get(FARMS_URL + "/" + farm.getId()).header(AUTH, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(farm.getId().toString()))
                .andExpect(jsonPath("$.name").value("PGTEST Home Farm"))
                .andExpect(jsonPath("$.townshipName").value(activeTownship.getName()))
                .andExpect(jsonPath("$.regionName").value(testRegion.getName()));
    }

    @Test
    void ownerCanViewArchivedFarm() throws Exception {
        Farm farm = saveFarm(profileA, activeTownship, "PGTEST Old Farm", "5.000",
                FarmStatus.ARCHIVED);

        mockMvc.perform(get(FARMS_URL + "/" + farm.getId()).header(AUTH, tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ARCHIVED"));
    }

    @Test
    void otherFarmerReceivesNotFoundForDetail() throws Exception {
        Farm farm = saveFarm(profileA, activeTownship, "PGTEST Home Farm", "5.000",
                FarmStatus.ACTIVE);

        mockMvc.perform(get(FARMS_URL + "/" + farm.getId()).header(AUTH, tokenB))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Farm not found"));
    }

    @Test
    void unknownFarmReceivesNotFound() throws Exception {
        mockMvc.perform(get(FARMS_URL + "/" + UUID.randomUUID()).header(AUTH, tokenA))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Farm not found"));
    }

    // ------------------------------------------------------------------
    // Update
    // ------------------------------------------------------------------

    @Test
    void ownerUpdatesOwnActiveFarmAndImmutableFieldsRemain() throws Exception {
        Farm farm = saveFarm(profileA, activeTownship, "PGTEST Old Name", "5.000",
                FarmStatus.ACTIVE);
        Instant createdAt = farmRepository.findById(farm.getId()).orElseThrow().getCreatedAt();

        mockMvc.perform(put(FARMS_URL + "/" + farm.getId())
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content(farmBody("PGTEST New Name", activeTownship.getId(), "9.250",
                                "16.0000000", "96.0000000")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(farm.getId().toString()))
                .andExpect(jsonPath("$.name").value("PGTEST New Name"))
                .andExpect(jsonPath("$.areaAcres").value(9.25))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.farmerId").doesNotExist());

        Farm updated = farmRepository.findById(farm.getId()).orElseThrow();
        assertThat(updated.getId()).isEqualTo(farm.getId());
        assertThat(updated.getFarmer().getId()).isEqualTo(profileA.getId());
        assertThat(updated.getStatus()).isEqualTo(FarmStatus.ACTIVE);
        assertThat(updated.getCreatedAt()).isEqualTo(createdAt);
        assertThat(updated.getName()).isEqualTo("PGTEST New Name");
        assertThat(updated.getAreaAcres()).isEqualByComparingTo("9.250");
    }

    @Test
    void updateArchivedFarmReturnsConflict() throws Exception {
        Farm farm = saveFarm(profileA, activeTownship, "PGTEST Old Farm", "5.000",
                FarmStatus.ARCHIVED);

        mockMvc.perform(put(FARMS_URL + "/" + farm.getId())
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content(farmBody("PGTEST New Name", activeTownship.getId(), "9.250",
                                null, null)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Farm is archived"));
    }

    @Test
    void inactiveProfileCannotUpdate() throws Exception {
        Farm farm = saveFarm(profileArchived, activeTownship, "PGTEST Old Farm", "5.000",
                FarmStatus.ACTIVE);

        mockMvc.perform(put(FARMS_URL + "/" + farm.getId())
                        .header(AUTH, tokenArchived)
                        .contentType(JSON)
                        .content(farmBody("PGTEST New Name", activeTownship.getId(), "9.250",
                                null, null)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Farmer profile is not active"));
    }

    @Test
    void updateWithInactiveTownshipReturnsConflict() throws Exception {
        Farm farm = saveFarm(profileA, activeTownship, "PGTEST Old Farm", "5.000",
                FarmStatus.ACTIVE);

        mockMvc.perform(put(FARMS_URL + "/" + farm.getId())
                        .header(AUTH, tokenA)
                        .contentType(JSON)
                        .content(farmBody("PGTEST New Name", inactiveTownship.getId(), "9.250",
                                null, null)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Township not active"));
    }

    @Test
    void updateOtherOwnerFarmReturnsNotFound() throws Exception {
        Farm farm = saveFarm(profileA, activeTownship, "PGTEST Home Farm", "5.000",
                FarmStatus.ACTIVE);

        mockMvc.perform(put(FARMS_URL + "/" + farm.getId())
                        .header(AUTH, tokenB)
                        .contentType(JSON)
                        .content(farmBody("PGTEST Hijacked", activeTownship.getId(), "9.250",
                                null, null)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Farm not found"));
    }

    // ------------------------------------------------------------------
    // Archive
    // ------------------------------------------------------------------

    @Test
    void deleteArchivesFarmWithoutPhysicalDeletion() throws Exception {
        Farm farm = saveFarm(profileA, activeTownship, "PGTEST Home Farm", "5.000",
                FarmStatus.ACTIVE);

        mockMvc.perform(delete(FARMS_URL + "/" + farm.getId()).header(AUTH, tokenA))
                .andExpect(status().isNoContent());

        Farm archived = farmRepository.findById(farm.getId()).orElseThrow();
        assertThat(archived.getStatus()).isEqualTo(FarmStatus.ARCHIVED);
        assertThat(farmRepository.findByFarmerId(profileA.getId())).hasSize(1);
    }

    @Test
    void repeatedDeleteReturnsNoContent() throws Exception {
        Farm farm = saveFarm(profileA, activeTownship, "PGTEST Home Farm", "5.000",
                FarmStatus.ARCHIVED);

        mockMvc.perform(delete(FARMS_URL + "/" + farm.getId()).header(AUTH, tokenA))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete(FARMS_URL + "/" + farm.getId()).header(AUTH, tokenA))
                .andExpect(status().isNoContent());

        assertThat(farmRepository.findById(farm.getId()).orElseThrow().getStatus())
                .isEqualTo(FarmStatus.ARCHIVED);
    }

    @Test
    void deleteOtherOwnerFarmReturnsNotFound() throws Exception {
        Farm farm = saveFarm(profileA, activeTownship, "PGTEST Home Farm", "5.000",
                FarmStatus.ACTIVE);

        mockMvc.perform(delete(FARMS_URL + "/" + farm.getId()).header(AUTH, tokenB))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Farm not found"));
    }

    // ------------------------------------------------------------------
    // PostgreSQL-specific behaviour
    // ------------------------------------------------------------------

    @Test
    void uuidMappingsRoundTrip() throws Exception {
        MvcResult result = create(tokenA, farmBody("PGTEST Uuid", activeTownship.getId(),
                "1.000", null, null))
                .andExpect(status().isCreated())
                .andReturn();

        UUID farmId = UUID.fromString(
                JsonPath.read(result.getResponse().getContentAsString(), "$.id"));
        assertThat(farmRepository.findById(farmId)).isPresent();
        assertThat(farmRepository.findByIdAndFarmerId(farmId, profileA.getId())).isPresent();
    }

    @Test
    void numericPrecisionAndScaleRoundTrip() throws Exception {
        MvcResult result = create(tokenA, farmBody("PGTEST Precision", activeTownship.getId(),
                "123456789.123", "89.1234567", "179.1234567"))
                .andExpect(status().isCreated())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        UUID farmId = UUID.fromString(JsonPath.read(body, "$.id"));

        Farm saved = farmRepository.findById(farmId).orElseThrow();
        assertThat(saved.getAreaAcres()).isEqualByComparingTo("123456789.123");
        assertThat(saved.getAreaAcres().scale()).isEqualTo(3);
        assertThat(saved.getLatitude()).isEqualByComparingTo("89.1234567");
        assertThat(saved.getLatitude().scale()).isEqualTo(7);
        assertThat(saved.getLongitude()).isEqualByComparingTo("179.1234567");
        assertThat(saved.getLongitude().scale()).isEqualTo(7);

        BigDecimal area = new BigDecimal(JsonPath.read(body, "$.areaAcres").toString());
        assertThat(area).isEqualByComparingTo("123456789.123");
    }

    @Test
    void timestampsUseTimestamptz() throws Exception {
        MvcResult result = create(tokenA, farmBody("PGTEST Timestamp", activeTownship.getId(),
                "1.000", null, null))
                .andExpect(status().isCreated())
                .andReturn();

        UUID farmId = UUID.fromString(
                JsonPath.read(result.getResponse().getContentAsString(), "$.id"));
        Farm saved = farmRepository.findById(farmId).orElseThrow();

        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isAfterOrEqualTo(saved.getCreatedAt());

        String columnType = jdbcTemplate.queryForObject(
                "SELECT pg_typeof(created_at)::text FROM farms WHERE id = ?",
                String.class, farmId);
        assertThat(columnType).isEqualTo("timestamp with time zone");
    }

    @Test
    void foreignKeyConstraintIsEnforced() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO farms (id, farmer_id, township_id, name, area_acres, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                UUID.randomUUID(), UUID.randomUUID(), activeTownship.getId(),
                "PGTEST FK", new BigDecimal("1.000"), "ACTIVE"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void checkConstraintsAreEnforced() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO farms (id, farmer_id, township_id, name, area_acres, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                UUID.randomUUID(), profileA.getId(), activeTownship.getId(),
                "PGTEST Check Area", BigDecimal.ZERO, "ACTIVE"))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO farms (id, farmer_id, township_id, name, area_acres, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                UUID.randomUUID(), profileA.getId(), activeTownship.getId(),
                "PGTEST Check Status", new BigDecimal("1.000"), "BOGUS"))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO farms (id, farmer_id, township_id, name, area_acres, "
                        + "latitude, longitude, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                UUID.randomUUID(), profileA.getId(), activeTownship.getId(),
                "PGTEST Check GPS", new BigDecimal("1.000"),
                new BigDecimal("91.0000000"), new BigDecimal("96.0000000"), "ACTIVE"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void entityGraphLoadsTownshipAndRegion() throws Exception {
        MvcResult result = create(tokenA, farmBody("PGTEST Graph", activeTownship.getId(),
                "1.000", null, null))
                .andExpect(status().isCreated())
                .andReturn();

        UUID farmId = UUID.fromString(
                JsonPath.read(result.getResponse().getContentAsString(), "$.id"));

        Farm loaded = farmRepository.findByIdAndFarmerId(farmId, profileA.getId()).orElseThrow();
        assertThat(loaded.getTownship().getName()).isEqualTo(activeTownship.getName());
        assertThat(loaded.getTownship().getRegion().getName()).isEqualTo(testRegion.getName());
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    @TestConfiguration
    static class FlywayGuardConfig {

        @Bean
        FlywayMigrationStrategy flywayMigrationStrategy(Environment environment) {
            return flyway -> {
                PostgresTestGuardInitializer.verify(environment);
                flyway.migrate();
            };
        }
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

    /**
     * Removes only records created by this test class. V11 regions and V14
     * townships never match these prefixes and are never touched.
     */
    private void cleanUp() {
        jdbcTemplate.update(
                "DELETE FROM farms WHERE farmer_id IN ("
                        + "SELECT fp.id FROM farmer_profiles fp "
                        + "JOIN users u ON u.id = fp.user_id WHERE u.email LIKE ?)",
                EMAIL_PREFIX + "%");
        jdbcTemplate.update(
                "DELETE FROM farmer_profiles WHERE user_id IN ("
                        + "SELECT id FROM users WHERE email LIKE ?)",
                EMAIL_PREFIX + "%");
        jdbcTemplate.update(
                "DELETE FROM townships WHERE source_pcode LIKE ?",
                PCODE_PREFIX + "%");
        jdbcTemplate.update(
                "DELETE FROM regions WHERE name LIKE ?",
                REGION_PREFIX + "%");
        jdbcTemplate.update(
                "DELETE FROM users WHERE email LIKE ?",
                EMAIL_PREFIX + "%");
    }
}
