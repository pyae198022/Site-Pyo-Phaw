package com.agripredict.auth.security;

import com.agripredict.farmer.entity.FarmerProfile;
import com.agripredict.farmer.repository.FarmerProfileRepository;
import com.agripredict.user.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final FarmerProfileRepository farmerProfileRepository;

    public CustomUserDetailsService(UserRepository userRepository,
                                    FarmerProfileRepository farmerProfileRepository) {
        this.userRepository = userRepository;
        this.farmerProfileRepository = farmerProfileRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        if (email == null || email.isBlank()) {
            throw new UsernameNotFoundException("User not found");
        }

        return userRepository.findByEmailIgnoreCase(email)
                .map(user -> new CustomUserDetails(
                        user,
                        farmerProfileRepository.findByUserId(user.getId())
                                .map(FarmerProfile::getId)
                                .orElse(null)))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    public UserDetails loadUserById(UUID id) throws UsernameNotFoundException {
        if (id == null) {
            throw new UsernameNotFoundException("User not found");
        }

        return userRepository.findById(id)
                .map(user -> new CustomUserDetails(
                        user,
                        farmerProfileRepository.findByUserId(user.getId())
                                .map(FarmerProfile::getId)
                                .orElse(null)))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}
