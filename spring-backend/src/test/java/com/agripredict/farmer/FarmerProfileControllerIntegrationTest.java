package com.agripredict.farmer;

import com.agripredict.auth.security.JwtService;
import com.agripredict.farmer.entity.FarmerProfile;
import com.agripredict.farmer.entity.FarmerProfileStatus;
import com.agripredict.farmer.repository.FarmerProfileRepository;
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

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FarmerProfileControllerIntegrationTest {

    private static final String PROFILE_URL = "/api/v1/farmer/profile";
    private static final String AUTH = HttpHeaders.AUTHORIZATION;
    private static final MediaType JSON = MediaType.APPLICATION_JSON;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FarmerProfileRepository farmerProfileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private User farmerA;
    private User farmerB;
    private String farmerAToken;
    private String farmerBToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        farmerProfileRepository.deleteAll();
        userRepository.deleteAll();

        farmerA = saveUser("farmer.a@example.com", UserRole.FARMER);
        farmerB = saveUser("farmer.b@example.com", UserRole.FARMER);
        User admin = saveUser("admin@example.com", UserRole.ADMIN);

        farmerAToken = bearer(farmerA);
        farmerBToken = bearer(farmerB);
        adminToken = bearer(admin);
    }

    @AfterEach
    void tearDown() {
        farmerProfileRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void farmerCreatesProfile() throws Exception {
        create(farmerAToken, """
                {"fullName":"Aung Aung","phoneNumber":"+959123456789",
                 "addressLine1":"No. 1","addressLine2":"Hlaing"}
                """)
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(JSON))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.fullName").value("Aung Aung"))
                .andExpect(jsonPath("$.phoneNumber").value("+959123456789"))
                .andExpect(jsonPath("$.addressLine1").value("No. 1"))
                .andExpect(jsonPath("$.addressLine2").value("Hlaing"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.userId").doesNotExist())
                .andExpect(jsonPath("$.user").doesNotExist());

        FarmerProfile saved = farmerProfileRepository.findByUserId(farmerA.getId())
                .orElseThrow();
        assertThat(saved.getUser().getId()).isEqualTo(farmerA.getId());
        assertThat(saved.getStatus()).isEqualTo(FarmerProfileStatus.ACTIVE);
    }

    @Test
    void farmerRetrievesOwnProfile() throws Exception {
        create(farmerAToken, """
                {"fullName":"Aung Aung","phoneNumber":"+959123456789"}
                """).andExpect(status().isCreated());

        mockMvc.perform(get(PROFILE_URL).header(AUTH, farmerAToken))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(JSON))
                .andExpect(jsonPath("$.fullName").value("Aung Aung"))
                .andExpect(jsonPath("$.phoneNumber").value("+959123456789"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.user").doesNotExist());
    }

    @Test
    void farmerUpdatesOwnProfileWithFullReplacement() throws Exception {
        MvcResult created = create(farmerAToken, """
                {"fullName":"Aung Aung","phoneNumber":"+959123456789",
                 "addressLine1":"No. 1","addressLine2":"Hlaing"}
                """).andExpect(status().isCreated()).andReturn();

        String id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");
        String createdAt =
                JsonPath.read(created.getResponse().getContentAsString(), "$.createdAt");

        mockMvc.perform(put(PROFILE_URL)
                        .header(AUTH, farmerAToken)
                        .contentType(JSON)
                        .content("""
                                {"fullName":"New Name","addressLine1":"New Address"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.fullName").value("New Name"))
                .andExpect(jsonPath("$.phoneNumber").value(nullValue()))
                .andExpect(jsonPath("$.addressLine1").value("New Address"))
                .andExpect(jsonPath("$.addressLine2").value(nullValue()))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.createdAt").value(createdAt));

        FarmerProfile saved = farmerProfileRepository.findByUserId(farmerA.getId())
                .orElseThrow();
        assertThat(saved.getPhoneNumber()).isNull();
        assertThat(saved.getAddressLine2()).isNull();
    }

    @Test
    void optionalFieldsMayBeOmitted() throws Exception {
        create(farmerAToken, "{}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value(nullValue()))
                .andExpect(jsonPath("$.phoneNumber").value(nullValue()))
                .andExpect(jsonPath("$.addressLine1").value(nullValue()))
                .andExpect(jsonPath("$.addressLine2").value(nullValue()))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void duplicateCreationReturnsConflict() throws Exception {
        create(farmerAToken, "{\"fullName\":\"First\"}")
                .andExpect(status().isCreated());

        create(farmerAToken, "{\"fullName\":\"Second\"}")
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Farmer profile already exists"));
    }

    @Test
    void missingProfileReturnsNotFound() throws Exception {
        mockMvc.perform(get(PROFILE_URL).header(AUTH, farmerBToken))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Farmer profile not found"));
    }

    @Test
    void adminIsForbidden() throws Exception {
        mockMvc.perform(get(PROFILE_URL).header(AUTH, adminToken))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Forbidden"));

        mockMvc.perform(post(PROFILE_URL)
                        .header(AUTH, adminToken)
                        .contentType(JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthenticatedRequestIsUnauthorized() throws Exception {
        mockMvc.perform(get(PROFILE_URL))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void clientCannotSetUserIdProfileIdOrStatus() throws Exception {
        UUID suppliedId = UUID.randomUUID();

        create(farmerAToken, """
                {"id":"%s","userId":"%s","status":"ARCHIVED","fullName":"Aung Aung"}
                """.formatted(suppliedId, farmerB.getId()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(not(suppliedId.toString())))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.userId").doesNotExist());

        FarmerProfile saved = farmerProfileRepository.findByUserId(farmerA.getId())
                .orElseThrow();
        assertThat(saved.getId()).isNotEqualTo(suppliedId);
        assertThat(saved.getUser().getId()).isEqualTo(farmerA.getId());
        assertThat(saved.getStatus()).isEqualTo(FarmerProfileStatus.ACTIVE);
    }

    @Test
    void farmerCannotAccessAnotherFarmersProfile() throws Exception {
        create(farmerAToken, "{\"fullName\":\"Aung Aung\"}")
                .andExpect(status().isCreated());

        mockMvc.perform(get(PROFILE_URL).header(AUTH, farmerBToken))
                .andExpect(status().isNotFound());

        mockMvc.perform(put(PROFILE_URL)
                        .header(AUTH, farmerBToken)
                        .contentType(JSON)
                        .content("{\"fullName\":\"Hijacked\"}"))
                .andExpect(status().isNotFound());

        FarmerProfile saved = farmerProfileRepository.findByUserId(farmerA.getId())
                .orElseThrow();
        assertThat(saved.getFullName()).isEqualTo("Aung Aung");
    }

    @Test
    void validationRejectsOverLengthFields() throws Exception {
        String tooLong = "a".repeat(151);

        create(farmerAToken, "{\"fullName\":\"%s\"}".formatted(tooLong))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.fullName").exists());

        assertThat(farmerProfileRepository.count()).isZero();
    }

    private ResultActions create(String token, String body) throws Exception {
        return mockMvc.perform(post(PROFILE_URL)
                .header(AUTH, token)
                .contentType(JSON)
                .content(body));
    }

    private User saveUser(String email, UserRole role) {
        return userRepository.saveAndFlush(
                new User(email, passwordEncoder.encode("secret123"), role));
    }

    private String bearer(User user) {
        return "Bearer " + jwtService.generateAccessToken(user);
    }
}
