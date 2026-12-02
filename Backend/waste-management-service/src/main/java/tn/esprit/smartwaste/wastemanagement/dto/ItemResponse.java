package tn.esprit.smartwaste.wastemanagement.dto;

import tn.esprit.smartwaste.wastemanagement.entity.ItemStatus;
import tn.esprit.smartwaste.wastemanagement.entity.WasteItem;

import java.time.Instant;

public record ItemResponse(Long id, String categoryCode, String nameFr, String nameAr, String nameEn,
                           String material, String binType, ItemStatus status,
                           Instant createdAt, Instant updatedAt, String updatedBy) {

    public static ItemResponse from(WasteItem i) {
        return new ItemResponse(i.getId(), i.getCategoryCode(), i.getNameFr(), i.getNameAr(), i.getNameEn(),
                i.getMaterial(), i.getBinType(), i.getStatus(), i.getCreatedAt(), i.getUpdatedAt(), i.getUpdatedBy());
    }
}
