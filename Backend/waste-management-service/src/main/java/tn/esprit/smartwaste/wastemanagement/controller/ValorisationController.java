package tn.esprit.smartwaste.wastemanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.smartwaste.wastemanagement.dto.ValorisationRequest;
import tn.esprit.smartwaste.wastemanagement.dto.ValorisationResponse;
import tn.esprit.smartwaste.wastemanagement.service.ValorisationService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/valorisation")
@Tag(name = "5. Valorisation", description = "Ce que deviennent les déchets d'une catégorie")
public class ValorisationController {

    private final ValorisationService service;

    public ValorisationController(ValorisationService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Informations de valorisation d'une catégorie")
    public List<ValorisationResponse> findByCategory(@RequestParam String categoryCode) {
        return service.findByCategory(categoryCode);
    }

    @PostMapping
    @Operation(summary = "Ajouter une information de valorisation")
    public ResponseEntity<ValorisationResponse> create(@Valid @RequestBody ValorisationRequest request) {
        ValorisationResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/valorisation/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une information de valorisation")
    public ValorisationResponse update(@PathVariable Long id, @Valid @RequestBody ValorisationRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une information de valorisation")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
