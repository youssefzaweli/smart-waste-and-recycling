package tn.esprit.smartwaste.wastemanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.smartwaste.wastemanagement.dto.*;
import tn.esprit.smartwaste.wastemanagement.entity.CategoryStatus;
import tn.esprit.smartwaste.wastemanagement.service.CategoryService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/waste-categories")
@Tag(name = "1. Catégories", description = "Catalogue des catégories de déchets")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lister les catégories (actives seulement par défaut)")
    public List<CategoryResponse> findAll(@RequestParam(defaultValue = "true") boolean activeOnly) {
        return service.findAll(activeOnly);
    }

    @GetMapping("/{code}")
    @Operation(summary = "Détail d'une catégorie par son code (ex. PLASTIC)")
    public CategoryResponse findByCode(@PathVariable String code) {
        return service.findByCode(code);
    }

    @GetMapping("/{code}/check")
    @Operation(summary = "Vérifier un code de catégorie (utilisé par MS1) : exists / active, jamais 404")
    public CategoryCheckResponse check(@PathVariable String code) {
        return service.check(code);
    }

    @GetMapping("/{code}/guidance")
    @Operation(summary = "Conseils complets d'une catégorie : consignes, valorisation, impact (MS1, MS6, frontend)")
    public CategoryGuidanceResponse guidance(@PathVariable String code) {
        return service.guidance(code);
    }

    @PostMapping
    @Operation(summary = "Ajouter une catégorie (agent / administrateur) - 409 si le code existe déjà")
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/waste-categories/" + created.code())).body(created);
    }

    @PutMapping("/{code}")
    @Operation(summary = "Modifier le nom, la couleur du bac ou le caractère recyclable")
    public CategoryResponse update(@PathVariable String code, @Valid @RequestBody CategoryUpdateRequest request) {
        return service.update(code, request);
    }

    @PatchMapping("/{code}/deactivate")
    @Operation(summary = "Désactiver une catégorie (elle reste en base)")
    public CategoryResponse deactivate(@PathVariable String code) {
        return service.changeStatus(code, CategoryStatus.INACTIVE);
    }

    @PatchMapping("/{code}/activate")
    @Operation(summary = "Réactiver une catégorie")
    public CategoryResponse activate(@PathVariable String code) {
        return service.changeStatus(code, CategoryStatus.ACTIVE);
    }
}
