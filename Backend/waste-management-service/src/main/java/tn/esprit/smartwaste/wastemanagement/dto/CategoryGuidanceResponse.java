package tn.esprit.smartwaste.wastemanagement.dto;

import java.util.List;

/** Tout ce qu'il faut savoir pour trier une catégorie : consignes, valorisation, facteurs d'impact (MS1, MS6, frontend). */
public record CategoryGuidanceResponse(CategoryResponse category,
                                       List<GuidelineResponse> guidelines,
                                       List<ValorisationResponse> valorisation,
                                       ImpactFactorResponse impactFactor) {
}
