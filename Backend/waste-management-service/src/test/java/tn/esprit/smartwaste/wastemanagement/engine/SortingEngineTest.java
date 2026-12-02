package tn.esprit.smartwaste.wastemanagement.engine;

import org.junit.jupiter.api.Test;
import tn.esprit.smartwaste.wastemanagement.dto.RuleResponse;
import tn.esprit.smartwaste.wastemanagement.entity.SortingDecision;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Tests du moteur de tri : aucune base de données, aucun Spring, juste la logique. */
class SortingEngineTest {

    private final SortingEngine engine = new SortingEngine();

    // Boîte de pizza : règle 1 "sale -> poubelle", règle 2 "par défaut -> recycler"
    private final List<RuleResponse> pizzaRules = List.of(
            rule(2L, 2, Map.of(), SortingDecision.RECYCLER),
            rule(1L, 1, Map.of("clean", false), SortingDecision.POUBELLE_ORDINAIRE));

    @Test
    void dirtyPizzaBoxGoesToGeneralWaste() {
        SortingEngine.Evaluation result = engine.evaluate(pizzaRules, Map.of("clean", false));

        assertThat(result.matchedRule()).isPresent();
        assertThat(result.matchedRule().get().decision()).isEqualTo(SortingDecision.POUBELLE_ORDINAIRE);
        assertThat(result.unansweredQuestions()).isEmpty();
    }

    @Test
    void cleanPizzaBoxIsRecycled() {
        SortingEngine.Evaluation result = engine.evaluate(pizzaRules, Map.of("clean", true));

        assertThat(result.matchedRule().get().decision()).isEqualTo(SortingDecision.RECYCLER);
    }

    @Test
    void missingAnswerSkipsTheRuleAndIsReportedAsAQuestion() {
        SortingEngine.Evaluation result = engine.evaluate(pizzaRules, Map.of());

        assertThat(result.matchedRule().get().id()).isEqualTo(2L);
        assertThat(result.unansweredQuestions()).containsExactly("clean");
    }

    @Test
    void answersAreComparedWithoutCaringAboutJsonType() {
        assertThat(SortingEngine.sameValue(false, "false")).isTrue();
        assertThat(SortingEngine.sameValue(1, "1.0")).isTrue();
        assertThat(SortingEngine.sameValue("Oui", "oui")).isTrue();
        assertThat(SortingEngine.sameValue(true, "false")).isFalse();
    }

    @Test
    void noMatchingRuleGivesAnEmptyResult() {
        List<RuleResponse> onlyConditional = List.of(rule(1L, 1, Map.of("broken", true), SortingDecision.POUBELLE_ORDINAIRE));

        SortingEngine.Evaluation result = engine.evaluate(onlyConditional, Map.of("broken", false));

        assertThat(result.matchedRule()).isEmpty();
    }

    private static RuleResponse rule(Long id, int priority, Map<String, Object> conditions, SortingDecision decision) {
        return new RuleResponse(id, 10L, priority, conditions, decision, "test", null, null, null);
    }
}
