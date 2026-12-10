package com.agripredict.location.service;

import com.agripredict.location.dto.RegionResponse;
import com.agripredict.location.dto.TownshipResponse;
import com.agripredict.location.entity.Region;
import com.agripredict.location.entity.RegionStatus;
import com.agripredict.location.entity.Township;
import com.agripredict.location.entity.TownshipStatus;
import com.agripredict.location.exception.RegionNotFoundException;
import com.agripredict.location.repository.RegionRepository;
import com.agripredict.location.repository.TownshipRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocationQueryServiceTest {

    @Mock
    private RegionRepository regionRepository;

    @Mock
    private TownshipRepository townshipRepository;

    @InjectMocks
    private LocationQueryService locationQueryService;

    @Test
    void mapsActiveRegionsToDtos() {
        Region bago = region("Bago");
        Region yangon = region("Yangon");
        when(regionRepository.findByStatusOrderByName(RegionStatus.ACTIVE))
                .thenReturn(List.of(bago, yangon));

        List<RegionResponse> regions = locationQueryService.listActiveRegions();

        assertThat(regions).extracting(RegionResponse::name)
                .containsExactly("Bago", "Yangon");
        assertThat(regions).extracting(RegionResponse::id)
                .containsExactly(bago.getId(), yangon.getId());
    }

    @Test
    void returnsActiveTownshipsForExistingRegion() {
        Region region = region("Yangon");
        Township hlaing = township(region, "Hlaing");
        Township insein = township(region, "Insein");
        when(regionRepository.existsById(region.getId())).thenReturn(true);
        when(townshipRepository.findByRegionIdAndStatusOrderByName(
                region.getId(), TownshipStatus.ACTIVE))
                .thenReturn(List.of(hlaing, insein));

        List<TownshipResponse> townships =
                locationQueryService.listActiveTownships(region.getId());

        assertThat(townships).extracting(TownshipResponse::name)
                .containsExactly("Hlaing", "Insein");
        assertThat(townships).extracting(TownshipResponse::nameMm)
                .containsExactly("Hlaing (MM)", "Insein (MM)");
        assertThat(townships).extracting(TownshipResponse::id)
                .containsExactly(hlaing.getId(), insein.getId());
    }

    @Test
    void throwsWhenRegionDoesNotExist() {
        UUID missingId = UUID.randomUUID();
        when(regionRepository.existsById(missingId)).thenReturn(false);

        assertThatThrownBy(() -> locationQueryService.listActiveTownships(missingId))
                .isInstanceOf(RegionNotFoundException.class);

        verify(regionRepository).existsById(missingId);
        verifyNoInteractions(townshipRepository);
    }

    private static Region region(String name) {
        Region region = new Region(name);
        region.setId(UUID.randomUUID());
        return region;
    }

    private static Township township(Region region, String name) {
        Township township = new Township(
                region, name, name + " (MM)", "PCODE-" + name);
        township.setId(UUID.randomUUID());
        return township;
    }
}
