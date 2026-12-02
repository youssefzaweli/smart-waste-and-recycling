package tn.esprit.smartwaste.wastemanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.smartwaste.wastemanagement.dto.ImpactEstimateRequest;
import tn.esprit.smartwaste.wastemanagement.dto.ImpactEstimateResponse;
import tn.esprit.smartwaste.wastemanagement.dto.ImpactFactorRequest;
import tn.esprit.smartwaste.wastemanagement.dto.ImpactFactorResponse;
import tn.esprit.smartwaste.wastemanagement.service.ImpactService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/impact")
@Tag(name = "6. Impact écologique", description = "Facteurs par kg recyclé et estimation de l'impact")
public class ImpactController {

    private final ImpactService service;

    public ImpactController(ImpactService service) {
        this.service = service;
    }

    @PostMapping("/estimate")
    @Operation(summary = "Estimer le CO2, l'énergie et l'eau économisés, ex. {\"lines\":[{\"categoryCode\":\"PLASTIC\",\"quantityKg\":3}]}")
    public ImpactEstimateResponse estimate(@Valid @RequestBody ImpactEstimateRequest request) {
        return service.estimate(request);
    }

    @GetMapping("/factors")
    @Operation(summary = "Lister les facteurs d'impact")
    public List<ImpactFactorResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/factors/{categoryCode}")
    @Operation(summary = "Facteurs d'impact d'une catégorie")
    public ImpactFactorResponse findByCategory(@PathVariable String categoryCode) {
        return service.findByCategory(categoryCode);
    }

    @PostMapping("/factors")
    @Operation(summary = "Ajouter les facteurs d'une catégorie - 409 s'ils existent déjà")
    public ResponseEntity<ImpactFactorResponse> create(@Valid @RequestBody ImpactFactorRequest request) {
        ImpactFactorResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/impact/factors/" + created.categoryCode())).body(created);
    }

    @PutMapping("/factors/{id}")
    @Operation(summary = "Modifier les facteurs d'une catégorie")
    public ImpactFactorResponse update(@PathVariable Long id, @Valid @RequestBody ImpactFactorRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/factors/{id}")
    @Operation(summary = "Supprimer les facteurs d'une catégorie")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
