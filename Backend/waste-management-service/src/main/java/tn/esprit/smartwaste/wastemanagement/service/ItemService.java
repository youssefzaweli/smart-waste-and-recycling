package tn.esprit.smartwaste.wastemanagement.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.smartwaste.wastemanagement.dto.*;
import tn.esprit.smartwaste.wastemanagement.engine.TextNormalizer;
import tn.esprit.smartwaste.wastemanagement.entity.ItemStatus;
import tn.esprit.smartwaste.wastemanagement.entity.UnmatchedSearch;
import tn.esprit.smartwaste.wastemanagement.entity.WasteItem;
import tn.esprit.smartwaste.wastemanagement.exception.BusinessRuleException;
import tn.esprit.smartwaste.wastemanagement.exception.ResourceNotFoundException;
import tn.esprit.smartwaste.wastemanagement.repository.UnmatchedSearchRepository;
import tn.esprit.smartwaste.wastemanagement.repository.WasteItemRepository;

import java.util.*;

/** Objets concrets : gestion (brouillon -> publié -> supprimé) et recherche multilingue FR / AR / EN. */
@Service
public class ItemService {

    private static final int MAX_RESULTS = 20;

    private final WasteItemRepository itemRepository;
    private final UnmatchedSearchRepository unmatchedSearchRepository;
    private final CategoryService categoryService;
    private final ItemCatalog itemCatalog;

    public ItemService(WasteItemRepository itemRepository, UnmatchedSearchRepository unmatchedSearchRepository,
                       CategoryService categoryService, ItemCatalog itemCatalog) {
        this.itemRepository = itemRepository;
        this.unmatchedSearchRepository = unmatchedSearchRepository;
        this.categoryService = categoryService;
        this.itemCatalog = itemCatalog;
    }

    /** Liste pour l'administration (brouillons inclus) ou pour le citoyen (publiés seulement). */
    @Transactional(readOnly = true)
    public List<ItemResponse> findAll(String categoryCode, boolean publishedOnly) {
        List<WasteItem> items;
        if (categoryCode != null && !categoryCode.isBlank()) {
            String code = CategoryService.normalizeCode(categoryCode);
            items = publishedOnly
                    ? itemRepository.findByCategoryCodeAndStatus(code, ItemStatus.PUBLISHED)
                    : itemRepository.findByStatusNot(ItemStatus.DELETED).stream()
                        .filter(i -> i.getCategoryCode().equals(code)).toList();
        } else {
            items = publishedOnly
                    ? itemRepository.findByStatus(ItemStatus.PUBLISHED)
                    : itemRepository.findByStatusNot(ItemStatus.DELETED);
        }
        return items.stream()
                .sorted(Comparator.comparing(WasteItem::getNameFr, String.CASE_INSENSITIVE_ORDER))
                .map(ItemResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ItemResponse findById(Long id) {
        return ItemResponse.from(getEntity(id));
    }

    @Transactional
    @CacheEvict(cacheNames = "itemCatalog", allEntries = true)
    public ItemResponse create(ItemRequest request) {
        String code = categoryService.requireActive(request.categoryCode()).getCode();
        WasteItem item = new WasteItem(code, request.nameFr().trim(), trimOrNull(request.nameAr()),
                trimOrNull(request.nameEn()), request.material(), request.binType());
        return ItemResponse.from(itemRepository.save(item));
    }

    @Transactional
    @CacheEvict(cacheNames = "itemCatalog", allEntries = true)
    public ItemResponse update(Long id, ItemRequest request) {
        WasteItem item = getEntity(id);
        item.setCategoryCode(categoryService.requireActive(request.categoryCode()).getCode());
        item.setNameFr(request.nameFr().trim());
        item.setNameAr(trimOrNull(request.nameAr()));
        item.setNameEn(trimOrNull(request.nameEn()));
        item.setMaterial(request.material());
        item.setBinType(request.binType());
        return ItemResponse.from(item);
    }

    /** Brouillon -> publié : l'objet devient visible dans la recherche du citoyen. */
    @Transactional
    @CacheEvict(cacheNames = "itemCatalog", allEntries = true)
    public ItemResponse publish(Long id) {
        WasteItem item = getEntity(id);
        item.setStatus(ItemStatus.PUBLISHED);
        return ItemResponse.from(item);
    }

    /** Suppression logique : l'objet reste en base (historique), mais n'apparaît plus nulle part. */
    @Transactional
    @CacheEvict(cacheNames = "itemCatalog", allEntries = true)
    public void delete(Long id) {
        getEntity(id).setStatus(ItemStatus.DELETED);
    }

    /**
     * Recherche multilingue dans les objets publiés.
     * Score : 3 = nom identique, 2 = le nom commence par la recherche, 1 = le nom contient tous les mots cherchés.
     * Une recherche sans résultat est enregistrée pour que l'administrateur complète le référentiel.
     *
     * @param lang "fr", "ar" ou "en" pour chercher dans une seule langue ; vide = les trois.
     */
    @Transactional
    public ItemSearchResponse search(String query, String lang) {
        String normalizedQuery = TextNormalizer.normalize(query);
        if (normalizedQuery.length() < 2) {
            throw new BusinessRuleException("La recherche doit contenir au moins 2 caractères");
        }
        Set<String> languages = languagesFor(lang);

        List<ItemSearchResult> results = new ArrayList<>();
        for (ItemResponse item : itemCatalog.publishedItems()) {
            ItemSearchResult best = null;
            for (String language : languages) {
                int score = score(nameIn(item, language), normalizedQuery);
                if (score > 0 && (best == null || score > best.score())) {
                    best = new ItemSearchResult(item, language, score);
                }
            }
            if (best != null) {
                results.add(best);
            }
        }
        results.sort(Comparator.comparingInt(ItemSearchResult::score).reversed()
                .thenComparing(r -> r.item().nameFr(), String.CASE_INSENSITIVE_ORDER));
        List<ItemSearchResult> top = results.stream().limit(MAX_RESULTS).toList();

        if (top.isEmpty()) {
            recordUnmatched(normalizedQuery, query.trim());
        }
        return new ItemSearchResponse(query.trim(), top.size(), top);
    }

    @Transactional(readOnly = true)
    public List<UnmatchedSearchResponse> unmatchedSearches() {
        return unmatchedSearchRepository.findAllByOrderBySearchCountDesc().stream()
                .map(UnmatchedSearchResponse::from).toList();
    }

    WasteItem getEntity(Long id) {
        return itemRepository.findById(id)
                .filter(i -> i.getStatus() != ItemStatus.DELETED)
                .orElseThrow(() -> new ResourceNotFoundException("Objet " + id + " introuvable"));
    }

    static int score(String name, String normalizedQuery) {
        String normalizedName = TextNormalizer.normalize(name);
        if (normalizedName.isEmpty()) {
            return 0;
        }
        if (normalizedName.equals(normalizedQuery)) {
            return 3;
        }
        if (normalizedName.startsWith(normalizedQuery)) {
            return 2;
        }
        for (String word : normalizedQuery.split(" ")) {
            if (!normalizedName.contains(word)) {
                return 0;
            }
        }
        return 1;
    }

    private void recordUnmatched(String normalizedQuery, String rawQuery) {
        String key = normalizedQuery.length() > 200 ? normalizedQuery.substring(0, 200) : normalizedQuery;
        String raw = rawQuery.length() > 200 ? rawQuery.substring(0, 200) : rawQuery;
        unmatchedSearchRepository.findByNormalizedQuery(key)
                .ifPresentOrElse(s -> s.recordAgain(raw),
                        () -> unmatchedSearchRepository.save(new UnmatchedSearch(key, raw)));
    }

    private static Set<String> languagesFor(String lang) {
        if (lang == null || lang.isBlank()) {
            return new LinkedHashSet<>(List.of("fr", "ar", "en"));
        }
        String l = lang.trim().toLowerCase(Locale.ROOT);
        if (!List.of("fr", "ar", "en").contains(l)) {
            throw new BusinessRuleException("Langue inconnue : " + lang + " (valeurs possibles : fr, ar, en)");
        }
        return Set.of(l);
    }

    private static String nameIn(ItemResponse item, String language) {
        return switch (language) {
            case "ar" -> item.nameAr();
            case "en" -> item.nameEn();
            default -> item.nameFr();
        };
    }

    private static String trimOrNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
