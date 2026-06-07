package com.contentstrategist.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum ContentType {
    REEL,
    POST,
    STORY;

    @JsonCreator
    public static ContentType from(String value) {
        return ContentType.valueOf(value.trim().toUpperCase());
    }
}
