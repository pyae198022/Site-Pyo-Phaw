package com.agripredict.location.exception;

import java.util.UUID;

public class RegionNotFoundException extends RuntimeException {

    public RegionNotFoundException(UUID regionId) {
        super("Region not found: " + regionId);
    }
}
