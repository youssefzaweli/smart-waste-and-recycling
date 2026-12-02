package tn.esprit.smartwaste.wastemanagement.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.smartwaste.wastemanagement.dto.ValorisationRequest;
import tn.esprit.smartwaste.wastemanagement.dto.ValorisationResponse;
import tn.esprit.smartwaste.wastemanagement.entity.ValorisationInfo;
import tn.esprit.smartwaste.wastemanagement.exception.ResourceNotFoundException;
import tn.esprit.smartwaste.wastemanagement.repository.ValorisationInfoRepository;

import java.util.List;

/** Informations de valorisation par catégorie (ce que devient le déchet), avec leur source publique. */
@Service
public class ValorisationService {

    private final ValorisationInfoRepository repository;
    private final CategoryService categoryService;

    public ValorisationService(ValorisationInfoRepository repository, CategoryService categoryService) {
        this.repository = repository;
        this.categoryService = categoryService;
    }

    @Transactional(readOnly = true)
    public List<ValorisationResponse> findByCategory(String categoryCode) {
        String code = categoryService.getEntity(categoryCode).getCode();
        return repository.findByCategoryCode(code).stream().map(ValorisationResponse::from).toList();
    }

    @Transactional
    @CacheEvict(cacheNames = "guidance", allEntries = true)
    public ValorisationResponse create(ValorisationRequest request) {
        String code = categoryService.requireActive(request.categoryCode()).getCode();
        return ValorisationResponse.from(repository.save(
                new ValorisationInfo(code, request.process(), request.result(), request.sourceReference())));
    }

    @Transactional
    @CacheEvict(cacheNames = "guidance", allEntries = true)
    public ValorisationResponse update(Long id, ValorisationRequest request) {
        ValorisationInfo info = getEntity(id);
        info.setCategoryCode(categoryService.requireActive(request.categoryCode()).getCode());
        info.setProcess(request.process());
        info.setResult(request.result());
        info.setSourceReference(request.sourceReference());
        return ValorisationResponse.from(info);
    }

    @Transactional
    @CacheEvict(cacheNames = "guidance", allEntries = true)
    public void delete(Long id) {
        repository.delete(getEntity(id));
    }

    private ValorisationInfo getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Information de valorisation " + id + " introuvable"));
    }
}
