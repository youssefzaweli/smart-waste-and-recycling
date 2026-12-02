package tn.esprit.smartwaste.wastemanagement.dto;

import tn.esprit.smartwaste.wastemanagement.entity.SeparationGuideline;

public record GuidelineResponse(Long id, String categoryCode, String preparation, String accepted, String refused) {

    public static GuidelineResponse from(SeparationGuideline g) {
        return new GuidelineResponse(g.getId(), g.getCategoryCode(), g.getPreparation(), g.getAccepted(), g.getRefused());
    }
}
