package tn.esprit.smartwaste.wastemanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Création ou modification d'un objet concret. Le nom français est obligatoire, l'arabe et l'anglais conseillés. */
public record ItemRequest(
        @NotBlank String categoryCode,
        @NotBlank @Size(max = 150) String nameFr,
        @Size(max = 150) String nameAr,
        @Size(max = 150) String nameEn,
        @Size(max = 100) String material,
        @Size(max = 100) String binType) {
}
