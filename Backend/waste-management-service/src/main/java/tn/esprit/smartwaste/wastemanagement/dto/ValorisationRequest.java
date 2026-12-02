package tn.esprit.smartwaste.wastemanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ValorisationRequest(
        @NotBlank String categoryCode,
        @NotBlank @Size(max = 1000) String process,
        @Size(max = 1000) String result,
        @Size(max = 500) String sourceReference) {
}
