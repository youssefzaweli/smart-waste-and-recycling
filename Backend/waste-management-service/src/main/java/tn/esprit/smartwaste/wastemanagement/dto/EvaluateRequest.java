package tn.esprit.smartwaste.wastemanagement.dto;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

/** Demande de décision : l'objet choisi et les réponses du citoyen, ex. {"itemId": 1, "answers": {"clean": false}}. */
public record EvaluateRequest(@NotNull Long itemId, Map<String, Object> answers) {
}
