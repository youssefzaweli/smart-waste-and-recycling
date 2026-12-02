package tn.esprit.smartwaste.wastemanagement.entity;

import jakarta.persistence.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Règle « SI condition ALORS décision » attachée à un objet.
 * Exemple : objet = boîte de pizza, conditions = {"clean": false}, décision = POUBELLE_ORDINAIRE.
 * Les règles d'un objet sont testées par priorité croissante (1 avant 2) ; la première qui correspond gagne.
 * Une règle sans condition ({}) correspond toujours : c'est la règle par défaut, à mettre en dernier.
 */
@Entity
@Table(name = "sorting_rule")
public class SortingRule extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long itemId;

    @Column(nullable = false)
    private int priority;

    /** Conditions stockées en JSON dans une colonne texte (voir ConditionsConverter). */
    @Convert(converter = ConditionsConverter.class)
    @Column(columnDefinition = "text")
    private Map<String, Object> conditions = new HashMap<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SortingDecision decision;

    /** Explication affichée au citoyen. */
    @Column(nullable = false, length = 500)
    private String explanation;

    protected SortingRule() { }

    public SortingRule(Long itemId, int priority, Map<String, Object> conditions,
                       SortingDecision decision, String explanation) {
        this.itemId = itemId;
        this.priority = priority;
        this.conditions = conditions == null ? new HashMap<>() : new HashMap<>(conditions);
        this.decision = decision;
        this.explanation = explanation;
    }

    public Long getId() { return id; }
    public Long getItemId() { return itemId; }
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }
    public Map<String, Object> getConditions() { return conditions; }
    public void setConditions(Map<String, Object> conditions) {
        this.conditions = conditions == null ? new HashMap<>() : new HashMap<>(conditions);
    }
    public SortingDecision getDecision() { return decision; }
    public void setDecision(SortingDecision decision) { this.decision = decision; }
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
}
