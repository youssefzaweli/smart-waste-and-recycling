package tn.esprit.smartwaste.wastemanagement.dto;

import tn.esprit.smartwaste.wastemanagement.entity.ValorisationInfo;

public record ValorisationResponse(Long id, String categoryCode, String process, String result, String sourceReference) {

    public static ValorisationResponse from(ValorisationInfo v) {
        return new ValorisationResponse(v.getId(), v.getCategoryCode(), v.getProcess(), v.getResult(), v.getSourceReference());
    }
}
