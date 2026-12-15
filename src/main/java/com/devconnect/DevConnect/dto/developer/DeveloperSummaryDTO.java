package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

/**
 * A bounded reference to a developer (id + name), used inside project responses
 * instead of embedding the whole Developer entity graph.
 */
public class DeveloperSummaryDTO {

    private final Long developerId;
    private final String name;

    public DeveloperSummaryDTO(Long developerId, String name) {
        this.developerId = developerId;
        this.name = name;
    }

    public static DeveloperSummaryDTO from(Developer developer) {
        return new DeveloperSummaryDTO(developer.getDeveloperId(), developer.getName());
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public String getName() {
        return name;
    }
}
