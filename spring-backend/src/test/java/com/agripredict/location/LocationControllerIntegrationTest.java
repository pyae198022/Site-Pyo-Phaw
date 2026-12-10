package com.agripredict.location;

import com.agripredict.auth.security.JwtService;
import com.agripredict.location.entity.Region;
import com.agripredict.location.entity.RegionStatus;
import com.agripredict.location.entity.Township;
import com.agripredict.location.entity.TownshipStatus;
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
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LocationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RegionRepository regionRepository;

    @Autowired
    private TownshipRepository townshipRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private Region yangon;
    private Region bago;
    private String farmerToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        townshipRepository.deleteAll();
        regionRepository.deleteAll();
        userRepository.deleteAll();

        yangon = regionRepository.saveAndFlush(new Region("Yangon"));
        bago = regionRepository.saveAndFlush(new Region("Bago"));

        Region chin = new Region("Chin");
        chin.setStatus(RegionStatus.INACTIVE);
        regionRepository.saveAndFlush(chin);

        Township hlaing = new Township(yangon, "Hlaing", "လှိုင်", "MMR013040");
        Township insein = new Township(yangon, "Insein", "အင်းစိန်", "MMR013001");
        Township dala = new Township(yangon, "Dala", "ဒလ", "MMR013030");
        dala.setStatus(TownshipStatus.INACTIVE);
        townshipRepository.saveAllAndFlush(List.of(hlaing, insein, dala));

        User farmer = userRepository.saveAndFlush(new User(
                "farmer@example.com", passwordEncoder.encode("secret123"), UserRole.FARMER));
        User admin = userRepository.saveAndFlush(new User(
                "admin@example.com", passwordEncoder.encode("secret123"), UserRole.ADMIN));

        farmerToken = jwtService.generateAccessToken(farmer);
        adminToken = jwtService.generateAccessToken(admin);
    }

    @AfterEach
    void tearDown() {
        townshipRepository.deleteAll();
        regionRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void returnsActiveRegionsInAlphabeticalOrder() throws Exception {
        mockMvc.perform(get("/api/v1/locations/regions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + farmerToken))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Bago"))
                .andExpect(jsonPath("$[1].name").value("Yangon"));
    }

    @Test
    void excludesInactiveRegions() throws Exception {
        mockMvc.perform(get("/api/v1/locations/regions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + farmerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name=='Chin')]").isEmpty());
    }

    @Test
    void returnsActiveTownshipsForRegionInAlphabeticalOrder() throws Exception {
        mockMvc.perform(get("/api/v1/locations/townships")
                        .param("regionId", yangon.getId().toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + farmerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Hlaing"))
                .andExpect(jsonPath("$[0].nameMm").value("လှိုင်"))
                .andExpect(jsonPath("$[0].sourcePcode").doesNotExist())
                .andExpect(jsonPath("$[1].name").value("Insein"))
                .andExpect(jsonPath("$[1].nameMm").value("အင်းစိန်"));
    }

    @Test
    void excludesInactiveTownships() throws Exception {
        mockMvc.perform(get("/api/v1/locations/townships")
                        .param("regionId", yangon.getId().toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + farmerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name=='Dala')]").isEmpty());
    }

    @Test
    void returnsEmptyListWhenRegionHasNoTownships() throws Exception {
        mockMvc.perform(get("/api/v1/locations/townships")
                        .param("regionId", bago.getId().toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + farmerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void rejectsInvalidRegionIdFormat() throws Exception {
        mockMvc.perform(get("/api/v1/locations/townships")
                        .param("regionId", "not-a-uuid")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + farmerToken))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Bad request"));
    }

    @Test
    void rejectsMissingRegionId() throws Exception {
        mockMvc.perform(get("/api/v1/locations/townships")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + farmerToken))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Bad request"));
    }

    @Test
    void returnsNotFoundForUnknownRegion() throws Exception {
        mockMvc.perform(get("/api/v1/locations/townships")
                        .param("regionId", UUID.randomUUID().toString())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + farmerToken))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Region not found"));
    }

    @Test
    void farmerCanAccessLocations() throws Exception {
        mockMvc.perform(get("/api/v1/locations/regions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + farmerToken))
                .andExpect(status().isOk());
    }

    @Test
    void adminCanAccessLocations() throws Exception {
        mockMvc.perform(get("/api/v1/locations/regions")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void unauthenticatedAccessIsDenied() throws Exception {
        mockMvc.perform(get("/api/v1/locations/regions"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON));
    }
}
