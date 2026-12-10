package com.agripredict.location.controller;

import com.agripredict.location.dto.RegionResponse;
import com.agripredict.location.dto.TownshipResponse;
import com.agripredict.location.service.LocationQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/locations")
public class LocationController {

    private final LocationQueryService locationQueryService;

    public LocationController(LocationQueryService locationQueryService) {
        this.locationQueryService = locationQueryService;
    }

    @GetMapping("/regions")
    public List<RegionResponse> regions() {
        return locationQueryService.listActiveRegions();
    }

    @GetMapping("/townships")
    public List<TownshipResponse> townships(@RequestParam UUID regionId) {
        return locationQueryService.listActiveTownships(regionId);
    }
}
