package tn.esprit.smartwaste.wastemanagement.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.smartwaste.wastemanagement.dto.RuleRequest;
import tn.esprit.smartwaste.wastemanagement.dto.RuleResponse;
import tn.esprit.smartwaste.wastemanagement.entity.SortingRule;
import tn.esprit.smartwaste.wastemanagement.exception.ConflictException;
import tn.esprit.smartwaste.wastemanagement.exception.ResourceNotFoundException;
import tn.esprit.smartwaste.wastemanagement.repository.SortingRuleRepository;

import java.util.List;

/** Gestion des règles de tri. Deux règles d'un même objet ne peuvent pas avoir la même priorité. */
@Service
public class RuleService {

    private final SortingRuleRepository ruleRepository;
    private final ItemService itemService;

    public RuleService(SortingRuleRepository ruleRepository, ItemService itemService) {
        this.ruleRepository = ruleRepository;
        this.itemService = itemService;
    }

    /** Règles d'un objet, triées par priorité. En cache : c'est ce que lit le moteur à chaque décision. */
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "rules", key = "#p0")
    public List<RuleResponse> rulesForItem(Long itemId) {
        return ruleRepository.findByItemIdOrderByPriorityAsc(itemId).stream().map(RuleResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public RuleResponse findById(Long id) {
        return RuleResponse.from(getEntity(id));
    }

    @Transactional
    @CacheEvict(cacheNames = "rules", key = "#p0.itemId()")
    public RuleResponse create(RuleRequest request) {
        itemService.getEntity(request.itemId());
        if (ruleRepository.existsByItemIdAndPriority(request.itemId(), request.priority())) {
            throw new ConflictException("L'objet " + request.itemId() + " a déjà une règle de priorité " + request.priority());
        }
        SortingRule rule = new SortingRule(request.itemId(), request.priority(), request.conditions(),
                request.decision(), request.explanation().trim());
        return RuleResponse.from(ruleRepository.save(rule));
    }

    @Transactional
    @CacheEvict(cacheNames = "rules", allEntries = true)
    public RuleResponse update(Long id, RuleRequest request) {
        SortingRule rule = getEntity(id);
        if (!rule.getItemId().equals(request.itemId())) {
            throw new ConflictException("Une règle ne change pas d'objet : supprimez-la et recréez-la");
        }
        if (rule.getPriority() != request.priority()
                && ruleRepository.existsByItemIdAndPriority(request.itemId(), request.priority())) {
            throw new ConflictException("L'objet " + request.itemId() + " a déjà une règle de priorité " + request.priority());
        }
        rule.setPriority(request.priority());
        rule.setConditions(request.conditions());
        rule.setDecision(request.decision());
        rule.setExplanation(request.explanation().trim());
        return RuleResponse.from(rule);
    }

    @Transactional
    @CacheEvict(cacheNames = "rules", allEntries = true)
    public void delete(Long id) {
        ruleRepository.delete(getEntity(id));
    }

    private SortingRule getEntity(Long id) {
        return ruleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Règle " + id + " introuvable"));
    }
}
