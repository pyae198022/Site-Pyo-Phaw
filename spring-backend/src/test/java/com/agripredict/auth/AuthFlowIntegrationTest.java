package com.agripredict.auth;

import com.agripredict.auth.security.JwtService;
import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import com.agripredict.user.entity.UserStatus;
import com.agripredict.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthFlowIntegrationTest {

    private static final String PHONE = "+959123456789";
    private static final String EMAIL = "farmer@example.com";
    private static final String PASSWORD = "secret123";
    private static final String INVALID_CREDENTIALS = "Invalid phone number or password";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();
    }

    @Test
    void registrationCreatesActiveFarmerWithHashedPassword() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(register(PHONE, EMAIL, PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.phone").value(PHONE))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.role").value("FARMER"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.accessToken").doesNotExist());

        User user = userRepository.findByPhoneNumber(PHONE).orElseThrow();
        assertThat(user.getEmail()).isEqualTo(EMAIL);
        assertThat(user.getRole()).isEqualTo(UserRole.FARMER);
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(user.getPasswordHash()).isNotEqualTo(PASSWORD);
        assertThat(passwordEncoder.matches(PASSWORD, user.getPasswordHash())).isTrue();
    }

    @Test
    void registrationNormalizesLocalMyanmarPhoneNumber() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(register("09 123 456 789", null, PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.phone").value(PHONE))
                .andExpect(jsonPath("$.email").doesNotExist());

        assertThat(userRepository.findByPhoneNumber(PHONE)).isPresent();
    }

    @Test
    void registrationWithoutEmailSucceeds() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(register(PHONE, null, PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.phone").value(PHONE))
                .andExpect(jsonPath("$.email").doesNotExist());

        User user = userRepository.findByPhoneNumber(PHONE).orElseThrow();
        assertThat(user.getEmail()).isNull();
    }

    @Test
    void duplicatePhoneIsRejected() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(register(PHONE, null, PASSWORD)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(register("09123456789", "other@example.com", "another123")))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Phone number already registered"))
                .andExpect(jsonPath("$.detail").value("Phone number is already registered"));
    }

    @Test
    void duplicateEmailIsRejectedCaseInsensitively() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(register(PHONE, EMAIL, PASSWORD)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(register("+959987654321", "FARMER@EXAMPLE.COM", "another123")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Email already registered"))
                .andExpect(jsonPath("$.detail").value("Email is already registered"));
    }

    @Test
    void malformedPhoneIsRejected() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(register("not-a-phone", null, PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Invalid phone number"));
    }

    @Test
    void registrationValidationReturnsProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(register(PHONE, EMAIL, "short")))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void missingPhoneOnRegistrationReturnsProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(register(null, EMAIL, PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.phone").exists());
    }

    @Test
    void loginReturnsBearerTokenAndSafeUser() throws Exception {
        User user = savePhoneUser(PASSWORD, UserStatus.ACTIVE, null);

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login(PHONE, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(1800))
                .andExpect(jsonPath("$.user.id").value(user.getId().toString()))
                .andExpect(jsonPath("$.user.phone").value(PHONE))
                .andExpect(jsonPath("$.user.email").value(EMAIL))
                .andExpect(jsonPath("$.user.role").value("FARMER"))
                .andExpect(jsonPath("$.user.passwordHash").doesNotExist())
                .andReturn();

        String token = objectMapper.readTree(
                        result.getResponse().getContentAsString())
                .get("accessToken")
                .asText();

        assertThat(jwtService.parseUserId(token)).isEqualTo(user.getId());
    }

    @Test
    void loginAcceptsLocalMyanmarFormat() throws Exception {
        savePhoneUser(PASSWORD, UserStatus.ACTIVE, null);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login("09 123 456 789", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.phone").value(PHONE));
    }

    @Test
    void legacyEmailAccountCanStillLogin() throws Exception {
        saveEmailUser(PASSWORD, UserStatus.ACTIVE, null);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login("FARMER@EXAMPLE.COM", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.phone").doesNotExist())
                .andExpect(jsonPath("$.user.email").value(EMAIL));
    }

    @Test
    void loginTokenAuthenticatesProtectedRequest() throws Exception {
        savePhoneUser(PASSWORD, UserStatus.ACTIVE, null);

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login(PHONE, PASSWORD)))
                .andExpect(status().isOk())
                .andReturn();

        String token = objectMapper.readTree(
                        result.getResponse().getContentAsString())
                .get("accessToken")
                .asText();

        mockMvc.perform(get("/api/v1/farms")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void wrongPasswordReturnsGenericUnauthorized() throws Exception {
        savePhoneUser(PASSWORD, UserStatus.ACTIVE, null);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login(PHONE, "wrong-password")))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.detail").value(INVALID_CREDENTIALS));
    }

    @Test
    void unknownPhoneReturnsGenericUnauthorized() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login("+959000000000", PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value(INVALID_CREDENTIALS));
    }

    @Test
    void inactiveUserCannotLogin() throws Exception {
        savePhoneUser(PASSWORD, UserStatus.INACTIVE, null);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login(PHONE, PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value(INVALID_CREDENTIALS));
    }

    @Test
    void softDeletedUserCannotLogin() throws Exception {
        savePhoneUser(PASSWORD, UserStatus.ACTIVE, Instant.now());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login(PHONE, PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value(INVALID_CREDENTIALS));
    }

    @Test
    void malformedJsonReturnsProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Malformed request body"));
    }

    private String register(String phone, String email, String password) throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("phone", phone);
        if (email != null) {
            payload.put("email", email);
        }
        payload.put("password", password);
        return objectMapper.writeValueAsString(payload);
    }

    private String login(String phone, String password) throws Exception {
        return objectMapper.writeValueAsString(
                Map.of("phone", phone, "password", password));
    }

    private User savePhoneUser(String rawPassword, UserStatus status, Instant deletedAt) {
        User user = new User(
                PHONE,
                EMAIL,
                passwordEncoder.encode(rawPassword),
                UserRole.FARMER);
        user.setStatus(status);
        user.setDeletedAt(deletedAt);
        return userRepository.saveAndFlush(user);
    }

    private User saveEmailUser(String rawPassword, UserStatus status, Instant deletedAt) {
        User user = new User(
                EMAIL,
                passwordEncoder.encode(rawPassword),
                UserRole.FARMER);
        user.setStatus(status);
        user.setDeletedAt(deletedAt);
        return userRepository.saveAndFlush(user);
    }
}
