package tn.esprit.smartwaste.wastemanagement.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.smartwaste.wastemanagement.dto.EvaluateRequest;
import tn.esprit.smartwaste.wastemanagement.dto.EvaluateResponse;
import tn.esprit.smartwaste.wastemanagement.dto.GuidelineResponse;
import tn.esprit.smartwaste.wastemanagement.dto.RuleResponse;
import tn.esprit.smartwaste.wastemanagement.engine.SortingEngine;
import tn.esprit.smartwaste.wastemanagement.entity.SortingDecision;
import tn.esprit.smartwaste.wastemanagement.entity.WasteCategory;
import tn.esprit.smartwaste.wastemanagement.entity.WasteItem;

import java.util.List;

/**
 * « Où jeter cet objet ? » : applique le moteur de règles à un objet et aux réponses du citoyen.
 * Si aucune règle ne correspond, la catégorie décide : recyclable -> RECYCLER, sinon POUBELLE_ORDINAIRE.
 */
@Service
public class SortingService {

    private final SortingEngine engine;
    private final RuleService ruleService;
    private final ItemService itemService;
    private final CategoryService categoryService;
    private final GuidelineService guidelineService;

    public SortingService(SortingEngine engine, RuleService ruleService, ItemService itemService,
                          CategoryService categoryService, GuidelineService guidelineService) {
        this.engine = engine;
        this.ruleService = ruleService;
        this.itemService = itemService;
        this.categoryService = categoryService;
        this.guidelineService = guidelineService;
    }

    @Transactional(readOnly = true)
    public EvaluateResponse evaluate(EvaluateRequest request) {
        WasteItem item = itemService.getEntity(request.itemId());
        WasteCategory category = categoryService.getEntity(item.getCategoryCode());
        List<RuleResponse> rules = ruleService.rulesForItem(item.getId());
        List<GuidelineResponse> guidelines = guidelineService.findByCategory(category.getCode());

        SortingEngine.Evaluation evaluation = engine.evaluate(rules, request.answers());

        if (evaluation.matchedRule().isPresent()) {
            RuleResponse rule = evaluation.matchedRule().get();
            return new EvaluateResponse(item.getId(), item.getNameFr(), category.getCode(),
                    rule.decision(), rule.explanation(), rule.id(), false,
                    evaluation.unansweredQuestions(), guidelines);
        }

        SortingDecision fallback = category.isRecyclable() ? SortingDecision.RECYCLER : SortingDecision.POUBELLE_ORDINAIRE;
        String explanation = "Aucune règle spécifique ne s'applique : décision par défaut de la catégorie "
                + category.getName() + (item.getBinType() != null ? " (" + item.getBinType() + ")" : "") + ".";
        return new EvaluateResponse(item.getId(), item.getNameFr(), category.getCode(),
                fallback, explanation, null, true, evaluation.unansweredQuestions(), guidelines);
    }
}
