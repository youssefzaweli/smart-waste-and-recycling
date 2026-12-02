package tn.esprit.smartwaste.wastemanagement.dto;

/** Réponse à MS1 : « ce code de catégorie existe-t-il et est-il actif ? » */
public record CategoryCheckResponse(String code, boolean exists, boolean active) {
}
