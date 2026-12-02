package tn.esprit.smartwaste.wastemanagement.dto;

import tn.esprit.smartwaste.wastemanagement.entity.SortingDecision;
import tn.esprit.smartwaste.wastemanagement.entity.SortingRule;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

public record RuleResponse(Long id, Long itemId, int priority, Map<String, Object> conditions,
                           SortingDecision decision, String explanation,
                           Instant createdAt, Instant updatedAt, String updatedBy) {

    public static RuleResponse from(SortingRule r) {
        return new RuleResponse(r.getId(), r.getItemId(), r.getPriority(), new LinkedHashMap<>(r.getConditions()),
                r.getDecision(), r.getExplanation(), r.getCreatedAt(), r.getUpdatedAt(), r.getUpdatedBy());
    }
}
