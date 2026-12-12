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
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (username == null || username.isBlank()) {
            throw new UsernameNotFoundException("User not found");
        }

        var account = username.indexOf('@') >= 0
                ? userRepository.findByEmailIgnoreCase(username)
                : userRepository.findByPhoneNumber(username);
        return account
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
