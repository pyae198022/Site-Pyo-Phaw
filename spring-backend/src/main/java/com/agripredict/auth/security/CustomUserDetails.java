package com.agripredict.auth.security;

import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class CustomUserDetails implements UserDetails {

    private final UUID id;
    private final UUID farmerProfileId;
    private final String loginId;
    private final String passwordHash;
    private final String role;
    private final boolean enabled;

    public CustomUserDetails(User user) {
        this(user, null);
    }

    public CustomUserDetails(User user, UUID farmerProfileId) {
        this.id = user.getId();
        this.farmerProfileId = farmerProfileId;
        this.loginId = user.getPhoneNumber() == null ? user.getEmail() : user.getPhoneNumber();
        this.passwordHash = user.getPasswordHash();
        this.role = user.getRole().name();
        this.enabled = user.getStatus() == UserStatus.ACTIVE
                && user.getDeletedAt() == null;
    }

    public UUID getId() {
        return id;
    }

    public UUID getFarmerProfileId() {
        return farmerProfileId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return loginId;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
