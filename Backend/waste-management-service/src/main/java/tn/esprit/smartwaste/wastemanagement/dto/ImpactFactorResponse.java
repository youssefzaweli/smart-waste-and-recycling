package tn.esprit.smartwaste.wastemanagement.dto;

import tn.esprit.smartwaste.wastemanagement.entity.ImpactFactor;

public record ImpactFactorResponse(Long id, String categoryCode, double co2PerKg, double energyPerKg,
                                   double waterPerKg, String source) {

    public static ImpactFactorResponse from(ImpactFactor f) {
        return new ImpactFactorResponse(f.getId(), f.getCategoryCode(), f.getCo2PerKg(), f.getEnergyPerKg(),
                f.getWaterPerKg(), f.getSource());
    }
}
