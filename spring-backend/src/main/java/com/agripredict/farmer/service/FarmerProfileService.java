package com.agripredict.farmer.service;

import com.agripredict.farmer.dto.FarmerProfileRequest;
import com.agripredict.farmer.dto.FarmerProfileResponse;
import com.agripredict.farmer.entity.FarmerProfile;
import com.agripredict.farmer.exception.FarmerProfileAlreadyExistsException;
import com.agripredict.farmer.exception.FarmerProfileNotFoundException;
import com.agripredict.farmer.repository.FarmerProfileRepository;
import com.agripredict.user.entity.User;
import com.agripredict.user.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Farmer profile business logic. Ownership is always derived from the
 * authenticated user's UUID supplied by the controller; client input is never
 * trusted for {@code userId}, profile ID, or status.
 */
@Service
public class FarmerProfileService {

    private final FarmerProfileRepository farmerProfileRepository;
    private final UserRepository userRepository;

    public FarmerProfileService(
            FarmerProfileRepository farmerProfileRepository,
            UserRepository userRepository) {
        this.farmerProfileRepository = farmerProfileRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public FarmerProfileResponse create(UUID authenticatedUserId, FarmerProfileRequest request) {
        if (farmerProfileRepository.existsByUserId(authenticatedUserId)) {
            throw new FarmerProfileAlreadyExistsException();
        }

        User user = userRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new UsernameNotFoundException("Authenticated user not found"));

        FarmerProfile profile = new FarmerProfile(user);
        applyFields(profile, request);

        try {
            return FarmerProfileResponse.from(
                    farmerProfileRepository.saveAndFlush(profile));
        } catch (DataIntegrityViolationException ex) {
            throw new FarmerProfileAlreadyExistsException();
        }
    }

    @Transactional(readOnly = true)
    public FarmerProfileResponse get(UUID authenticatedUserId) {
        return FarmerProfileResponse.from(findOwnedProfile(authenticatedUserId));
    }

    /**
     * Full replacement semantics (PUT): optional fields are set to the request
     * value, so an omitted or null field clears the stored value. ID, owner,
     * status, and creation timestamp are never modified.
     */
    @Transactional
    public FarmerProfileResponse update(UUID authenticatedUserId, FarmerProfileRequest request) {
        FarmerProfile profile = findOwnedProfile(authenticatedUserId);
        applyFields(profile, request);
        return FarmerProfileResponse.from(
                farmerProfileRepository.saveAndFlush(profile));
    }

    private FarmerProfile findOwnedProfile(UUID authenticatedUserId) {
        return farmerProfileRepository.findByUserId(authenticatedUserId)
                .orElseThrow(FarmerProfileNotFoundException::new);
    }

    private void applyFields(FarmerProfile profile, FarmerProfileRequest request) {
        profile.setFullName(request.fullName());
        profile.setPhoneNumber(request.phoneNumber());
        profile.setAddressLine1(request.addressLine1());
        profile.setAddressLine2(request.addressLine2());
    }
}
