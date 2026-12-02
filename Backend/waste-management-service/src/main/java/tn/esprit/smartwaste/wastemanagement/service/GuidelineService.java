package tn.esprit.smartwaste.wastemanagement.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.smartwaste.wastemanagement.dto.GuidelineRequest;
import tn.esprit.smartwaste.wastemanagement.dto.GuidelineResponse;
import tn.esprit.smartwaste.wastemanagement.entity.SeparationGuideline;
import tn.esprit.smartwaste.wastemanagement.exception.ResourceNotFoundException;
import tn.esprit.smartwaste.wastemanagement.repository.SeparationGuidelineRepository;

import java.util.List;

/** Consignes de séparation par catégorie (préparer, accepté, refusé). */
@Service
public class GuidelineService {

    private final SeparationGuidelineRepository repository;
    private final CategoryService categoryService;

    public GuidelineService(SeparationGuidelineRepository repository, CategoryService categoryService) {
        this.repository = repository;
        this.categoryService = categoryService;
    }

    @Transactional(readOnly = true)
    public List<GuidelineResponse> findByCategory(String categoryCode) {
        String code = categoryService.getEntity(categoryCode).getCode();
        return repository.findByCategoryCode(code).stream().map(GuidelineResponse::from).toList();
    }

    @Transactional
    @CacheEvict(cacheNames = "guidance", allEntries = true)
    public GuidelineResponse create(GuidelineRequest request) {
        String code = categoryService.requireActive(request.categoryCode()).getCode();
        return GuidelineResponse.from(repository.save(
                new SeparationGuideline(code, request.preparation(), request.accepted(), request.refused())));
    }

    @Transactional
    @CacheEvict(cacheNames = "guidance", allEntries = true)
    public GuidelineResponse update(Long id, GuidelineRequest request) {
        SeparationGuideline guideline = getEntity(id);
        guideline.setCategoryCode(categoryService.requireActive(request.categoryCode()).getCode());
        guideline.setPreparation(request.preparation());
        guideline.setAccepted(request.accepted());
        guideline.setRefused(request.refused());
        return GuidelineResponse.from(guideline);
    }

    @Transactional
    @CacheEvict(cacheNames = "guidance", allEntries = true)
    public void delete(Long id) {
        repository.delete(getEntity(id));
    }

    private SeparationGuideline getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consigne " + id + " introuvable"));
    }
}
