package com.agripredict.farmer.service;

import com.agripredict.farmer.dto.FarmRequest;
import com.agripredict.farmer.dto.FarmResponse;
import com.agripredict.farmer.entity.Farm;
import com.agripredict.farmer.entity.FarmStatus;
import com.agripredict.farmer.entity.FarmerProfile;
import com.agripredict.farmer.entity.FarmerProfileStatus;
import com.agripredict.farmer.exception.FarmArchivedException;
import com.agripredict.farmer.exception.FarmNotFoundException;
import com.agripredict.farmer.exception.FarmerProfileNotActiveException;
import com.agripredict.farmer.exception.FarmerProfileNotFoundException;
import com.agripredict.farmer.exception.TownshipNotActiveException;
import com.agripredict.farmer.exception.TownshipNotFoundException;
import com.agripredict.farmer.repository.FarmRepository;
import com.agripredict.farmer.repository.FarmerProfileRepository;
import com.agripredict.location.entity.Township;
import com.agripredict.location.entity.TownshipStatus;
import com.agripredict.location.repository.TownshipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Farm business logic. Ownership is always derived from the authenticated
 * user's UUID supplied by the controller; client input is never trusted for
 * the owner, farm id, status, or timestamps.
 *
 * <p>Create/update require an ACTIVE farmer profile and an ACTIVE township.
 * Reads and archival only require that the profile exists so that archived
 * profiles can still view and archive their existing farms.</p>
 */
@Service
public class FarmService {

    private final FarmRepository farmRepository;
    private final FarmerProfileRepository farmerProfileRepository;
    private final TownshipRepository townshipRepository;

    public FarmService(
            FarmRepository farmRepository,
            FarmerProfileRepository farmerProfileRepository,
            TownshipRepository townshipRepository) {
        this.farmRepository = farmRepository;
        this.farmerProfileRepository = farmerProfileRepository;
        this.townshipRepository = townshipRepository;
    }

    @Transactional
    public FarmResponse create(UUID authenticatedUserId, FarmRequest request) {
        FarmerProfile profile = requireActiveProfile(authenticatedUserId);
        Township township = requireActiveTownship(request.townshipId());

        Farm farm = new Farm(profile, township, request.name(), request.areaAcres());
        farm.setLatitude(request.latitude());
        farm.setLongitude(request.longitude());
        farm.setStatus(FarmStatus.ACTIVE);

        return FarmResponse.from(farmRepository.saveAndFlush(farm));
    }

    @Transactional(readOnly = true)
    public List<FarmResponse> list(UUID authenticatedUserId, FarmStatus status) {
        FarmerProfile profile = findProfile(authenticatedUserId);
        return farmRepository
                .findByFarmerIdAndStatusOrderByCreatedAtDesc(profile.getId(), status)
                .stream()
                .map(FarmResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public FarmResponse get(UUID authenticatedUserId, UUID farmId) {
        FarmerProfile profile = findProfile(authenticatedUserId);
        return FarmResponse.from(findOwnedFarm(farmId, profile.getId()));
    }

    @Transactional
    public FarmResponse update(UUID authenticatedUserId, UUID farmId, FarmRequest request) {
        FarmerProfile profile = requireActiveProfile(authenticatedUserId);
        Farm farm = findOwnedFarm(farmId, profile.getId());

        if (farm.getStatus() == FarmStatus.ARCHIVED) {
            throw new FarmArchivedException(farmId);
        }

        Township township = requireActiveTownship(request.townshipId());

        farm.setName(request.name());
        farm.setTownship(township);
        farm.setAreaAcres(request.areaAcres());
        farm.setLatitude(request.latitude());
        farm.setLongitude(request.longitude());

        return FarmResponse.from(farmRepository.saveAndFlush(farm));
    }

    @Transactional
    public void archive(UUID authenticatedUserId, UUID farmId) {
        FarmerProfile profile = findProfile(authenticatedUserId);
        Farm farm = findOwnedFarm(farmId, profile.getId());

        if (farm.getStatus() != FarmStatus.ARCHIVED) {
            farm.setStatus(FarmStatus.ARCHIVED);
            farmRepository.saveAndFlush(farm);
        }
    }

    private FarmerProfile findProfile(UUID authenticatedUserId) {
        return farmerProfileRepository.findByUserId(authenticatedUserId)
                .orElseThrow(FarmerProfileNotFoundException::new);
    }

    private FarmerProfile requireActiveProfile(UUID authenticatedUserId) {
        FarmerProfile profile = findProfile(authenticatedUserId);
        if (profile.getStatus() != FarmerProfileStatus.ACTIVE) {
            throw new FarmerProfileNotActiveException();
        }
        return profile;
    }

    private Township requireActiveTownship(UUID townshipId) {
        Township township = townshipRepository.findById(townshipId)
                .orElseThrow(() -> new TownshipNotFoundException(townshipId));
        if (township.getStatus() != TownshipStatus.ACTIVE) {
            throw new TownshipNotActiveException(townshipId);
        }
        return township;
    }

    private Farm findOwnedFarm(UUID farmId, UUID farmerProfileId) {
        return farmRepository.findByIdAndFarmerId(farmId, farmerProfileId)
                .orElseThrow(() -> new FarmNotFoundException(farmId));
    }
}
