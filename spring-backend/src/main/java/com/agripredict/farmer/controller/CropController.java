package com.agripredict.farmer.controller;

import com.agripredict.farmer.dto.CropResponse;
import com.agripredict.farmer.entity.Crop;
import com.agripredict.farmer.entity.CropStatus;
import com.agripredict.farmer.entity.CropType;
import com.agripredict.farmer.repository.CropRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;

/**
 * Read-only crop lookup used by list/filter UIs (e.g. the cultivation-guide
 * crop filter). Previously no crop list endpoint existed, so callers had to
 * hardcode crop ids.
 *
 * <p>Protected by the general {@code /api/v1/** → authenticated()} rule.</p>
 */
@RestController
@RequestMapping("/api/v1/crops")
@RequiredArgsConstructor
public class CropController {

    private final CropRepository cropRepository;

    @GetMapping
    public List<CropResponse> listOfficialCrops() {
        return cropRepository.findAllByCropTypeAndStatus(CropType.OFFICIAL, CropStatus.ACTIVE)
                .stream()
                .sorted(Comparator.comparing(Crop::getName))
                .map(crop -> new CropResponse(crop.getId(), crop.getName(), crop.getCategoryId()))
                .toList();
    }
}
