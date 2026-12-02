package tn.esprit.smartwaste.wastemanagement.dto;

import java.util.List;

/** Estimation d'impact écologique. Les valeurs sont des ordres de grandeur, pas des mesures. */
public record ImpactEstimateResponse(List<LineResult> lines,
                                     double totalCo2Kg, double totalEnergyKwh, double totalWaterLiters,
                                     List<String> categoriesWithoutFactor,
                                     String disclaimer) {

    public record LineResult(String categoryCode, double quantityKg,
                             double co2Kg, double energyKwh, double waterLiters, String source) {
    }
}
