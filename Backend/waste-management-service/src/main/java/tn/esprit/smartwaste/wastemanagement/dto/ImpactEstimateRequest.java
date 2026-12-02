package tn.esprit.smartwaste.wastemanagement.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

/** Ex. {"lines": [{"categoryCode": "PLASTIC", "quantityKg": 3}, {"categoryCode": "GLASS", "quantityKg": 2.5}]} */
public record ImpactEstimateRequest(@NotEmpty List<@Valid Line> lines) {

    public record Line(@NotBlank String categoryCode, @NotNull @Positive Double quantityKg) {
    }
}
