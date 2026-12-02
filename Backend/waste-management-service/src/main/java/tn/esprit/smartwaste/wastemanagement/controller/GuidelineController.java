package tn.esprit.smartwaste.wastemanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.smartwaste.wastemanagement.dto.GuidelineRequest;
import tn.esprit.smartwaste.wastemanagement.dto.GuidelineResponse;
import tn.esprit.smartwaste.wastemanagement.service.GuidelineService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/guidelines")
@Tag(name = "4. Consignes", description = "Consignes de séparation par catégorie")
public class GuidelineController {

    private final GuidelineService service;

    public GuidelineController(GuidelineService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Consignes d'une catégorie")
    public List<GuidelineResponse> findByCategory(@RequestParam String categoryCode) {
        return service.findByCategory(categoryCode);
    }

    @PostMapping
    @Operation(summary = "Ajouter une consigne")
    public ResponseEntity<GuidelineResponse> create(@Valid @RequestBody GuidelineRequest request) {
        GuidelineResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/guidelines/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une consigne")
    public GuidelineResponse update(@PathVariable Long id, @Valid @RequestBody GuidelineRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une consigne")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
