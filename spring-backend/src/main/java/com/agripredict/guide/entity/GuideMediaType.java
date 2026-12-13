package com.agripredict.guide.entity;

/**
 * Media kind for guide illustrations. Stored as VARCHAR(10) with a CHECK
 * constraint in V18. Media is referenced by URL only (no upload pipeline).
 */
public enum GuideMediaType {
    IMAGE,
    VIDEO
}
