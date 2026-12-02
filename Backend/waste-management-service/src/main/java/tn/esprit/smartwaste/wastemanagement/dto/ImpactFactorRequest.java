package tn.esprit.smartwaste.wastemanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** Facteurs par kg recyclé : CO2 évité (kg), énergie économisée (kWh), eau économisée (litres), et leur source. */
public record ImpactFactorRequest(
        @NotBlank String categoryCode,
        @NotNull @PositiveOrZero Double co2PerKg,
        @NotNull @PositiveOrZero Double energyPerKg,
        @NotNull @PositiveOrZero Double waterPerKg,
        @NotBlank @Size(max = 500) String source) {
}
