package tn.esprit.smartwaste.wastemanagement.engine;

import org.springframework.stereotype.Component;
import tn.esprit.smartwaste.wastemanagement.dto.RuleResponse;

import java.math.BigDecimal;
import java.util.*;

/**
 * Moteur de décision de tri (Java pur, testable sans base de données).
 *
 * Principe : les règles d'un objet sont testées par priorité croissante ;
 * la PREMIÈRE dont toutes les conditions correspondent aux réponses du citoyen est appliquée.
 *
 * Exemple pour une boîte de pizza :
 *   règle 1 : {"clean": false} -> POUBELLE_ORDINAIRE   (carton gras)
 *   règle 2 : {}               -> RECYCLER             (règle par défaut)
 *   réponses {"clean": false}  -> règle 1 appliquée.
 *
 * Une condition dont la réponse est absente ne correspond pas : la règle est ignorée,
 * et la question est renvoyée dans "unansweredQuestions" pour que le frontend puisse la poser.
 */
@Component
public class SortingEngine {

    /** Résultat : la règle appliquée (vide si aucune) et les questions non répondues des règles testées avant elle. */
    public record Evaluation(Optional<RuleResponse> matchedRule, List<String> unansweredQuestions) { }

    public Evaluation evaluate(List<RuleResponse> rules, Map<String, Object> answers) {
        Map<String, Object> safeAnswers = answers == null ? Map.of() : answers;
        List<RuleResponse> ordered = new ArrayList<>(rules);
        ordered.sort(Comparator.comparingInt(RuleResponse::priority));

        Set<String> unanswered = new LinkedHashSet<>();
        for (RuleResponse rule : ordered) {
            if (matches(rule.conditions(), safeAnswers)) {
                return new Evaluation(Optional.of(rule), List.copyOf(unanswered));
            }
            // On note les questions que le citoyen n'a pas renseignées pour cette règle
            for (String key : rule.conditions().keySet()) {
                if (!safeAnswers.containsKey(key)) {
                    unanswered.add(key);
                }
            }
        }
        return new Evaluation(Optional.empty(), List.copyOf(unanswered));
    }

    /** Toutes les conditions doivent être présentes dans les réponses avec la même valeur. */
    boolean matches(Map<String, Object> conditions, Map<String, Object> answers) {
        for (Map.Entry<String, Object> condition : conditions.entrySet()) {
            if (!answers.containsKey(condition.getKey())) {
                return false;
            }
            if (!sameValue(condition.getValue(), answers.get(condition.getKey()))) {
                return false;
            }
        }
        return true;
    }

    /** Compare sans tenir compte du type JSON : false == "false", 1 == 1.0 == "1", "Oui" == "oui". */
    static boolean sameValue(Object expected, Object actual) {
        return normalize(expected).equals(normalize(actual));
    }

    private static String normalize(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Number number) {
            return new BigDecimal(number.toString()).stripTrailingZeros().toPlainString();
        }
        String text = value.toString().trim().toLowerCase(Locale.ROOT);
        try {
            return new BigDecimal(text).stripTrailingZeros().toPlainString();
        } catch (NumberFormatException notANumber) {
            return text;
        }
    }
}
