package tn.esprit.smartwaste.wastemanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Création d'une catégorie. Le code est en MAJUSCULES (ex. PLASTIC) et ne change plus ensuite. */
public record CategoryRequest(
        @NotBlank @Pattern(regexp = "[A-Z][A-Z0-9_]{1,39}", message = "code en majuscules, ex. PLASTIC ou PAPER_CARDBOARD")
        String code,
        @NotBlank @Size(max = 100) String name,
        @Size(max = 40) String binColor,
        @NotNull Boolean recyclable) {
}
