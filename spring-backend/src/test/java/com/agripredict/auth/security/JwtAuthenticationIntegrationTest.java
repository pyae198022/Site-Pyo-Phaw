package com.agripredict.auth.security;

import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import com.agripredict.user.entity.UserStatus;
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

import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class JwtAuthenticationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private String adminToken;
    private String farmerToken;
    private String inactiveToken;
    private String softDeletedToken;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        User admin = save("admin@example.com", UserRole.ADMIN, UserStatus.ACTIVE, null);
        User farmer = save("farmer@example.com", UserRole.FARMER, UserStatus.ACTIVE, null);
        User inactive = save("inactive@example.com", UserRole.FARMER, UserStatus.INACTIVE, null);
        User softDeleted = save(
                "deleted@example.com", UserRole.FARMER, UserStatus.ACTIVE, Instant.now());

        adminToken = jwtService.generateAccessToken(admin);
        farmerToken = jwtService.generateAccessToken(farmer);
        inactiveToken = jwtService.generateAccessToken(inactive);
        softDeletedToken = jwtService.generateAccessToken(softDeleted);
    }

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();
    }

    @Test
    void adminTokenAllowsAdminRoute() throws Exception {
        mockMvc.perform(get("/api/v1/admin/ping")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void farmerTokenCannotAccessAdminRoute() throws Exception {
        mockMvc.perform(get("/api/v1/admin/ping")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + farmerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void farmerTokenAuthenticatesGeneralApiRoute() throws Exception {
        mockMvc.perform(get("/api/v1/farms")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + farmerToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void missingTokenIsRejected() throws Exception {
        mockMvc.perform(get("/api/v1/farms"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidTokenIsRejected() throws Exception {
        mockMvc.perform(get("/api/v1/farms")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void inactiveUserTokenIsRejected() throws Exception {
        mockMvc.perform(get("/api/v1/farms")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + inactiveToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void softDeletedUserTokenIsRejected() throws Exception {
        mockMvc.perform(get("/api/v1/farms")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + softDeletedToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void publicHealthEndpointIgnoresInvalidToken() throws Exception {
        mockMvc.perform(get("/actuator/health")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt"))
                .andExpect(status().isOk());
    }

    private User save(
            String email, UserRole role, UserStatus status, Instant deletedAt) {
        User user = new User(email, passwordEncoder.encode("secret123"), role);
        user.setStatus(status);
        user.setDeletedAt(deletedAt);
        return userRepository.saveAndFlush(user);
    }
}
