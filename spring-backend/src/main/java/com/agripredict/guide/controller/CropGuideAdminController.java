package com.agripredict.guide.controller;

import com.agripredict.guide.dto.CropGuideAdminDetailResponse;
import com.agripredict.guide.dto.CropGuideAdminResponse;
import com.agripredict.guide.dto.CropGuideRequest;
import com.agripredict.guide.dto.CropGuideStageAdminResponse;
import com.agripredict.guide.dto.CropGuideStageRequest;
import com.agripredict.guide.dto.FertilizerGuideAdminResponse;
import com.agripredict.guide.dto.FertilizerGuideRequest;
import com.agripredict.guide.dto.GuideSourceAdminResponse;
import com.agripredict.guide.dto.GuideSourceRequest;
import com.agripredict.guide.dto.PagedCropGuidesResponse;
import com.agripredict.guide.dto.PestDiseaseGuideAdminResponse;
import com.agripredict.guide.dto.PestDiseaseGuideRequest;
import com.agripredict.guide.service.CropGuideAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

/**
 * Admin cultivation-guide endpoints.
 *
 * <p>Protected by the existing URL rule
 * {@code /api/v1/admin/** → hasRole("ADMIN")} in
 * {@link com.agripredict.config.SecurityConfig}. No method-level security is
 * used here because {@code @EnableMethodSecurity} is not active in this
 * project; the URL rule is the enforced control.</p>
 *
 * <p>Publishing is always an explicit action - creating or updating a guide
 * keeps it in DRAFT.</p>
 */
@RestController
@RequestMapping("/api/v1/admin/crop-guides")
@RequiredArgsConstructor
public class CropGuideAdminController {

    private final CropGuideAdminService adminService;

    @GetMapping
    public PagedCropGuidesResponse listAll(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "lang", defaultValue = "en") String lang) {
        return adminService.listAll(page, size, lang);
    }

    @GetMapping("/{guideId}")
    public CropGuideAdminDetailResponse getDetail(@PathVariable UUID guideId) {
        return adminService.getDetail(guideId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CropGuideAdminResponse createGuide(@Valid @RequestBody CropGuideRequest request) {
        return adminService.createGuide(request);
    }

    @PutMapping("/{guideId}")
    public CropGuideAdminResponse updateGuide(
            @PathVariable UUID guideId, @Valid @RequestBody CropGuideRequest request) {
        return adminService.updateGuide(guideId, request);
    }

    @PatchMapping("/{guideId}/publish")
    public CropGuideAdminResponse publish(
            @PathVariable UUID guideId,
            @RequestParam(name = "reviewedBy", required = false) String reviewedBy) {
        return adminService.publish(guideId, reviewedBy);
    }

    @PatchMapping("/{guideId}/archive")
    public CropGuideAdminResponse archive(@PathVariable UUID guideId) {
        return adminService.archive(guideId);
    }

    @PostMapping("/{guideId}/stages")
    public ResponseEntity<CropGuideStageAdminResponse> addStage(
            @PathVariable UUID guideId, @Valid @RequestBody CropGuideStageRequest request) {
        CropGuideStageAdminResponse created = adminService.addStage(guideId, request);
        return ResponseEntity
                .created(URI.create("/api/v1/admin/crop-guide-stages/" + created.id()))
                .body(created);
    }

    @PostMapping("/{guideId}/fertilizers")
    @ResponseStatus(HttpStatus.CREATED)
    public FertilizerGuideAdminResponse addFertilizer(
            @PathVariable UUID guideId, @Valid @RequestBody FertilizerGuideRequest request) {
        return adminService.addFertilizer(guideId, request);
    }

    @PostMapping("/{guideId}/pests")
    @ResponseStatus(HttpStatus.CREATED)
    public PestDiseaseGuideAdminResponse addPest(
            @PathVariable UUID guideId, @Valid @RequestBody PestDiseaseGuideRequest request) {
        return adminService.addPest(guideId, request);
    }

    @PostMapping("/{guideId}/sources")
    @ResponseStatus(HttpStatus.CREATED)
    public GuideSourceAdminResponse addSource(
            @PathVariable UUID guideId, @Valid @RequestBody GuideSourceRequest request) {
        return adminService.addSource(guideId, request);
    }
}
