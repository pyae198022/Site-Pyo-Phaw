package com.agripredict.auth.service;

import com.agripredict.auth.dto.AuthResponse;
import com.agripredict.auth.dto.LoginRequest;
import com.agripredict.auth.dto.RegisterRequest;
import com.agripredict.auth.dto.UserResponse;
import com.agripredict.auth.exception.EmailAlreadyExistsException;
import com.agripredict.auth.exception.PhoneAlreadyExistsException;
import com.agripredict.auth.security.CustomUserDetails;
import com.agripredict.auth.security.JwtService;
import com.agripredict.user.entity.User;
import com.agripredict.user.entity.UserRole;
import com.agripredict.user.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String phone = MyanmarPhoneNumber.normalize(request.phone());
        String email = normalizeOptionalEmail(request.email());
        if (userRepository.existsByPhoneNumber(phone)) {
            throw new PhoneAlreadyExistsException();
        }
        if (email != null && userRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailAlreadyExistsException();
        }

        User user = new User(
                phone,
                email,
                passwordEncoder.encode(request.password()),
                UserRole.FARMER);

        try {
            return UserResponse.from(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException ex) {
            throw new PhoneAlreadyExistsException();
        }
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String phone = request.phone().trim();
        String username = phone.indexOf('@') >= 0 ? normalizeEmail(phone) : MyanmarPhoneNumber.normalize(phone);
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, request.password()));

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        String token = jwtService.generateAccessToken(user);
        return AuthResponse.of(
                token,
                jwtService.getExpirationSeconds(),
                UserResponse.from(user));
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String normalizeOptionalEmail(String email) {
        return email == null || email.isBlank() ? null : normalizeEmail(email);
    }
}
