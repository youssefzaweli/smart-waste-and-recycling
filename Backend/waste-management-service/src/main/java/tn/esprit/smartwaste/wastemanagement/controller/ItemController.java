package tn.esprit.smartwaste.wastemanagement.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.smartwaste.wastemanagement.dto.ItemRequest;
import tn.esprit.smartwaste.wastemanagement.dto.ItemResponse;
import tn.esprit.smartwaste.wastemanagement.dto.ItemSearchResponse;
import tn.esprit.smartwaste.wastemanagement.dto.UnmatchedSearchResponse;
import tn.esprit.smartwaste.wastemanagement.service.ItemService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/items")
@Tag(name = "2. Objets", description = "Objets concrets (FR / AR / EN) et recherche multilingue")
public class ItemController {

    private final ItemService service;

    public ItemController(ItemService service) {
        this.service = service;
    }

    @GetMapping("/search")
    @Operation(summary = "Où jeter cet objet ? Recherche en français, arabe ou anglais (ex. q=boite pizza)")
    public ItemSearchResponse search(@RequestParam String q, @RequestParam(required = false) String lang) {
        return service.search(q, lang);
    }

    @GetMapping("/unmatched-searches")
    @Operation(summary = "Recherches sans résultat, les plus fréquentes d'abord (pour compléter le référentiel)")
    public List<UnmatchedSearchResponse> unmatchedSearches() {
        return service.unmatchedSearches();
    }

    @GetMapping
    @Operation(summary = "Lister les objets (publiés seulement par défaut), éventuellement d'une catégorie")
    public List<ItemResponse> findAll(@RequestParam(required = false) String categoryCode,
                                      @RequestParam(defaultValue = "true") boolean publishedOnly) {
        return service.findAll(categoryCode, publishedOnly);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail d'un objet")
    public ItemResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @Operation(summary = "Ajouter un objet (créé en brouillon : à publier ensuite)")
    public ResponseEntity<ItemResponse> create(@Valid @RequestBody ItemRequest request) {
        ItemResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/items/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un objet")
    public ItemResponse update(@PathVariable Long id, @Valid @RequestBody ItemRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/publish")
    @Operation(summary = "Publier un objet : il devient visible dans la recherche du citoyen")
    public ItemResponse publish(@PathVariable Long id) {
        return service.publish(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un objet (suppression logique)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
