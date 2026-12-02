package tn.esprit.smartwaste.wastemanagement.dto;

import tn.esprit.smartwaste.wastemanagement.entity.CategoryStatus;
import tn.esprit.smartwaste.wastemanagement.entity.WasteCategory;

import java.time.Instant;

public record CategoryResponse(Long id, String code, String name, String binColor, boolean recyclable,
                               CategoryStatus status, Instant createdAt, Instant updatedAt, String updatedBy) {

    public static CategoryResponse from(WasteCategory c) {
        return new CategoryResponse(c.getId(), c.getCode(), c.getName(), c.getBinColor(), c.isRecyclable(),
                c.getStatus(), c.getCreatedAt(), c.getUpdatedAt(), c.getUpdatedBy());
    }
}
