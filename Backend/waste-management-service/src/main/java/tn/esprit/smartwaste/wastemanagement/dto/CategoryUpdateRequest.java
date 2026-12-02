package tn.esprit.smartwaste.wastemanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Modification d'une catégorie (le code ne se modifie pas : les autres services le référencent). */
public record CategoryUpdateRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 40) String binColor,
        @NotNull Boolean recyclable) {
}
