package tn.esprit.smartwaste.wastemanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.smartwaste.wastemanagement.dto.EvaluateRequest;
import tn.esprit.smartwaste.wastemanagement.dto.EvaluateResponse;
import tn.esprit.smartwaste.wastemanagement.dto.RuleRequest;
import tn.esprit.smartwaste.wastemanagement.dto.RuleResponse;
import tn.esprit.smartwaste.wastemanagement.service.RuleService;
import tn.esprit.smartwaste.wastemanagement.service.SortingService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/sorting")
@Tag(name = "3. Moteur de tri", description = "Règles « SI condition ALORS décision » et décision de tri")
public class SortingController {

    private final SortingService sortingService;
    private final RuleService ruleService;

    public SortingController(SortingService sortingService, RuleService ruleService) {
        this.sortingService = sortingService;
        this.ruleService = ruleService;
    }

    @PostMapping("/evaluate")
    @Operation(summary = "Décision de tri pour un objet et les réponses du citoyen, ex. {\"itemId\":1,\"answers\":{\"clean\":false}}")
    public EvaluateResponse evaluate(@Valid @RequestBody EvaluateRequest request) {
        return sortingService.evaluate(request);
    }

    @GetMapping("/rules")
    @Operation(summary = "Règles d'un objet, par priorité")
    public List<RuleResponse> rulesForItem(@RequestParam Long itemId) {
        return ruleService.rulesForItem(itemId);
    }

    @GetMapping("/rules/{id}")
    @Operation(summary = "Détail d'une règle")
    public RuleResponse findRule(@PathVariable Long id) {
        return ruleService.findById(id);
    }

    @PostMapping("/rules")
    @Operation(summary = "Ajouter une règle - 409 si l'objet a déjà une règle de même priorité")
    public ResponseEntity<RuleResponse> createRule(@Valid @RequestBody RuleRequest request) {
        RuleResponse created = ruleService.create(request);
        return ResponseEntity.created(URI.create("/api/sorting/rules/" + created.id())).body(created);
    }

    @PutMapping("/rules/{id}")
    @Operation(summary = "Modifier une règle")
    public RuleResponse updateRule(@PathVariable Long id, @Valid @RequestBody RuleRequest request) {
        return ruleService.update(id, request);
    }

    @DeleteMapping("/rules/{id}")
    @Operation(summary = "Supprimer une règle")
    public ResponseEntity<Void> deleteRule(@PathVariable Long id) {
        ruleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
