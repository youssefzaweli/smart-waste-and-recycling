package tn.esprit.smartwaste.wastemanagement.dto;

import tn.esprit.smartwaste.wastemanagement.entity.SortingDecision;

import java.util.List;

/**
 * Décision de tri renvoyée au citoyen.
 * defaultApplied = true quand aucune règle n'a correspondu : on applique la décision par défaut de la catégorie.
 * unansweredQuestions = conditions non renseignées (le frontend peut les poser pour affiner la décision).
 */
public record EvaluateResponse(Long itemId, String itemName, String categoryCode,
                               SortingDecision decision, String explanation,
                               Long appliedRuleId, boolean defaultApplied,
                               List<String> unansweredQuestions,
                               List<GuidelineResponse> guidelines) {
}
