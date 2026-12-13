package com.agripredict.guide.entity;

/**
 * Publication workflow status of a cultivation guide. Stored as VARCHAR(20)
 * with a CHECK constraint in V18. Only PUBLISHED guides are visible through
 * the farmer-facing APIs.
 */
public enum GuideStatus {
    DRAFT,
    PUBLISHED,
    ARCHIVED
}
