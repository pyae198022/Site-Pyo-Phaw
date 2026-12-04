package com.agripredict.auth.security;

import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import com.agripredict.user.entity.UserStatus;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class JwtAuthenticationFilterTest {

    private static final UUID USER_ID =
            UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final String VALID_TOKEN = "valid-token";

    private final JwtService jwtService = mock(JwtService.class);
    private final CustomUserDetailsService userDetailsService =
            mock(CustomUserDetailsService.class);
    private final JwtAuthenticationFilter filter =
            new JwtAuthenticationFilter(jwtService, userDetailsService);

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void validBearerTokenAuthenticatesUserAndContinuesChain() throws Exception {
        CustomUserDetails details = details(UserStatus.ACTIVE);
        when(jwtService.parseUserId(VALID_TOKEN)).thenReturn(USER_ID);
        when(userDetailsService.loadUserById(USER_ID)).thenReturn(details);

        MockHttpServletRequest request = requestWithAuthorization("Bearer " + VALID_TOKEN);
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, new MockHttpServletResponse(), chain);

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNotNull();
        assertThat(authentication.isAuthenticated()).isTrue();
        assertThat(authentication.getPrincipal()).isSameAs(details);
        assertThat(authentication.getCredentials()).isNull();
        assertThat(authentication.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_FARMER");
        assertThat(authentication.getDetails())
                .isInstanceOf(WebAuthenticationDetails.class);
        assertThat(chain.getRequest()).isSameAs(request);
        verify(jwtService).parseUserId(VALID_TOKEN);
        verify(userDetailsService).loadUserById(USER_ID);
    }

    @Test
    void bearerSchemeIsCaseInsensitive() throws Exception {
        when(jwtService.parseUserId(VALID_TOKEN)).thenReturn(USER_ID);
        when(userDetailsService.loadUserById(USER_ID))
                .thenReturn(details(UserStatus.ACTIVE));

        filter.doFilter(
                requestWithAuthorization("bearer " + VALID_TOKEN),
                new MockHttpServletResponse(),
                new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication())
                .isNotNull();
    }

    @Test
    void missingAuthorizationHeaderLeavesContextEmpty() throws Exception {
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(
                new MockHttpServletRequest(),
                new MockHttpServletResponse(),
                chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        assertThat(chain.getRequest()).isNotNull();
        verifyNoInteractions(jwtService, userDetailsService);
    }

    @Test
    void nonBearerAuthorizationIsIgnored() throws Exception {
        filter.doFilter(
                requestWithAuthorization("Basic dXNlcjpwYXNz"),
                new MockHttpServletResponse(),
                new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verifyNoInteractions(jwtService, userDetailsService);
    }

    @Test
    void emptyBearerTokenIsIgnored() throws Exception {
        filter.doFilter(
                requestWithAuthorization("Bearer    "),
                new MockHttpServletResponse(),
                new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verifyNoInteractions(jwtService, userDetailsService);
    }

    @Test
    void invalidTokenIsIgnored() throws Exception {
        when(jwtService.parseUserId(VALID_TOKEN))
                .thenThrow(new JwtException("invalid"));

        MockFilterChain chain = new MockFilterChain();
        filter.doFilter(
                requestWithAuthorization("Bearer " + VALID_TOKEN),
                new MockHttpServletResponse(),
                chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        assertThat(chain.getRequest()).isNotNull();
        verifyNoInteractions(userDetailsService);
    }

    @Test
    void unknownUserIsIgnored() throws Exception {
        when(jwtService.parseUserId(VALID_TOKEN)).thenReturn(USER_ID);
        when(userDetailsService.loadUserById(USER_ID))
                .thenThrow(new UsernameNotFoundException("User not found"));

        MockFilterChain chain = new MockFilterChain();
        filter.doFilter(
                requestWithAuthorization("Bearer " + VALID_TOKEN),
                new MockHttpServletResponse(),
                chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        assertThat(chain.getRequest()).isNotNull();
    }

    @Test
    void disabledUserIsNotAuthenticated() throws Exception {
        when(jwtService.parseUserId(VALID_TOKEN)).thenReturn(USER_ID);
        when(userDetailsService.loadUserById(USER_ID))
                .thenReturn(details(UserStatus.INACTIVE));

        MockFilterChain chain = new MockFilterChain();
        filter.doFilter(
                requestWithAuthorization("Bearer " + VALID_TOKEN),
                new MockHttpServletResponse(),
                chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        assertThat(chain.getRequest()).isNotNull();
    }

    @Test
    void existingAuthenticationIsNotOverwritten() throws Exception {
        Authentication existing = new UsernamePasswordAuthenticationToken(
                "existing", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        SecurityContextHolder.getContext().setAuthentication(existing);

        filter.doFilter(
                requestWithAuthorization("Bearer " + VALID_TOKEN),
                new MockHttpServletResponse(),
                new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication())
                .isSameAs(existing);
        verifyNoInteractions(jwtService, userDetailsService);
    }

    private static MockHttpServletRequest requestWithAuthorization(
            String authorization) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", authorization);
        return request;
    }

    private static CustomUserDetails details(UserStatus status) {
        User user = new User(
                "farmer@example.com",
                "$2a$12$abcdefghijklmnopqrstuv",
                UserRole.FARMER);
        ReflectionTestUtils.setField(user, "id", USER_ID);
        user.setStatus(status);
        return new CustomUserDetails(user);
    }
}
