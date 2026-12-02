package tn.esprit.smartwaste.wastemanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GuidelineRequest(
        @NotBlank String categoryCode,
        @NotBlank @Size(max = 1000) String preparation,
        @Size(max = 1000) String accepted,
        @Size(max = 1000) String refused) {
}
