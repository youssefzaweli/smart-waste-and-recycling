package tn.esprit.smartwaste.wastemanagement.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.smartwaste.wastemanagement.dto.*;
import tn.esprit.smartwaste.wastemanagement.entity.CategoryStatus;
import tn.esprit.smartwaste.wastemanagement.entity.WasteCategory;
import tn.esprit.smartwaste.wastemanagement.exception.BusinessRuleException;
import tn.esprit.smartwaste.wastemanagement.exception.ConflictException;
import tn.esprit.smartwaste.wastemanagement.exception.ResourceNotFoundException;
import tn.esprit.smartwaste.wastemanagement.repository.ImpactFactorRepository;
import tn.esprit.smartwaste.wastemanagement.repository.SeparationGuidelineRepository;
import tn.esprit.smartwaste.wastemanagement.repository.ValorisationInfoRepository;
import tn.esprit.smartwaste.wastemanagement.repository.WasteCategoryRepository;

import java.util.List;
import java.util.Locale;

/** Catégories de déchets : catalogue, vérification d'un code (MS1) et conseils complets d'une catégorie (MS1, MS6). */
@Service
public class CategoryService {

    private final WasteCategoryRepository categoryRepository;
    private final SeparationGuidelineRepository guidelineRepository;
    private final ValorisationInfoRepository valorisationRepository;
    private final ImpactFactorRepository impactFactorRepository;

    public CategoryService(WasteCategoryRepository categoryRepository,
                           SeparationGuidelineRepository guidelineRepository,
                           ValorisationInfoRepository valorisationRepository,
                           ImpactFactorRepository impactFactorRepository) {
        this.categoryRepository = categoryRepository;
        this.guidelineRepository = guidelineRepository;
        this.valorisationRepository = valorisationRepository;
        this.impactFactorRepository = impactFactorRepository;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "categories", key = "#p0")
    public List<CategoryResponse> findAll(boolean activeOnly) {
        List<WasteCategory> categories = activeOnly
                ? categoryRepository.findByStatusOrderByNameAsc(CategoryStatus.ACTIVE)
                : categoryRepository.findAllByOrderByNameAsc();
        return categories.stream().map(CategoryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "category", key = "#p0.trim().toUpperCase()")
    public CategoryResponse findByCode(String code) {
        return CategoryResponse.from(getEntity(code));
    }

    /** Utilisé par MS1 avant d'enregistrer une déclaration : pas d'erreur 404, juste exists / active. */
    @Transactional(readOnly = true)
    public CategoryCheckResponse check(String code) {
        String normalized = normalizeCode(code);
        return categoryRepository.findByCode(normalized)
                .map(c -> new CategoryCheckResponse(normalized, true, c.getStatus() == CategoryStatus.ACTIVE))
                .orElse(new CategoryCheckResponse(normalized, false, false));
    }

    /** Consignes + valorisation + facteurs d'impact d'une catégorie, en un seul appel. */
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "guidance", key = "#p0.trim().toUpperCase()")
    public CategoryGuidanceResponse guidance(String code) {
        WasteCategory category = getEntity(code);
        String c = category.getCode();
        return new CategoryGuidanceResponse(
                CategoryResponse.from(category),
                guidelineRepository.findByCategoryCode(c).stream().map(GuidelineResponse::from).toList(),
                valorisationRepository.findByCategoryCode(c).stream().map(ValorisationResponse::from).toList(),
                impactFactorRepository.findByCategoryCode(c).map(ImpactFactorResponse::from).orElse(null));
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "categories", allEntries = true),
            @CacheEvict(cacheNames = "category", allEntries = true),
            @CacheEvict(cacheNames = "guidance", allEntries = true)})
    public CategoryResponse create(CategoryRequest request) {
        String code = normalizeCode(request.code());
        if (categoryRepository.existsByCode(code)) {
            throw new ConflictException("La catégorie " + code + " existe déjà");
        }
        WasteCategory saved = categoryRepository.save(
                new WasteCategory(code, request.name().trim(), request.binColor(), request.recyclable()));
        return CategoryResponse.from(saved);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "categories", allEntries = true),
            @CacheEvict(cacheNames = "category", allEntries = true),
            @CacheEvict(cacheNames = "guidance", allEntries = true)})
    public CategoryResponse update(String code, CategoryUpdateRequest request) {
        WasteCategory category = getEntity(code);
        category.setName(request.name().trim());
        category.setBinColor(request.binColor());
        category.setRecyclable(request.recyclable());
        return CategoryResponse.from(category);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "categories", allEntries = true),
            @CacheEvict(cacheNames = "category", allEntries = true),
            @CacheEvict(cacheNames = "guidance", allEntries = true)})
    public CategoryResponse changeStatus(String code, CategoryStatus status) {
        WasteCategory category = getEntity(code);
        category.setStatus(status);
        return CategoryResponse.from(category);
    }

    /** Pour les autres services : la catégorie doit exister ET être active, sinon on refuse. */
    @Transactional(readOnly = true)
    public WasteCategory requireActive(String code) {
        WasteCategory category = getEntity(code);
        if (category.getStatus() != CategoryStatus.ACTIVE) {
            throw new BusinessRuleException("La catégorie " + category.getCode() + " est désactivée");
        }
        return category;
    }

    WasteCategory getEntity(String code) {
        String normalized = normalizeCode(code);
        return categoryRepository.findByCode(normalized)
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie " + normalized + " introuvable"));
    }

    static String normalizeCode(String code) {
        return code == null ? "" : code.trim().toUpperCase(Locale.ROOT);
    }
}
