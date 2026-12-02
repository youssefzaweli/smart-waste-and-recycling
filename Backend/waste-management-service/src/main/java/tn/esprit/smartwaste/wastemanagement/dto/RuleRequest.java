package tn.esprit.smartwaste.wastemanagement.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.esprit.smartwaste.wastemanagement.entity.SortingDecision;

import java.util.Map;

/**
 * Règle de tri. Exemple :
 * {"itemId": 1, "priority": 1, "conditions": {"clean": false},
 *  "decision": "POUBELLE_ORDINAIRE", "explanation": "Un carton souillé par des graisses ne se recycle pas."}
 */
public record RuleRequest(
        @NotNull Long itemId,
        @NotNull @Min(1) Integer priority,
        Map<String, Object> conditions,
        @NotNull SortingDecision decision,
        @NotBlank @Size(max = 500) String explanation) {
}
