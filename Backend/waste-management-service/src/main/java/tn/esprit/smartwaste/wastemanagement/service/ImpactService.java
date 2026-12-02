package tn.esprit.smartwaste.wastemanagement.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.smartwaste.wastemanagement.dto.ImpactEstimateRequest;
import tn.esprit.smartwaste.wastemanagement.dto.ImpactEstimateResponse;
import tn.esprit.smartwaste.wastemanagement.dto.ImpactFactorRequest;
import tn.esprit.smartwaste.wastemanagement.dto.ImpactFactorResponse;
import tn.esprit.smartwaste.wastemanagement.entity.ImpactFactor;
import tn.esprit.smartwaste.wastemanagement.exception.ConflictException;
import tn.esprit.smartwaste.wastemanagement.exception.ResourceNotFoundException;
import tn.esprit.smartwaste.wastemanagement.repository.ImpactFactorRepository;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Facteurs d'impact par catégorie et estimation de l'impact écologique d'une quantité recyclée. */
@Service
public class ImpactService {

    static final String DISCLAIMER = "Estimation à partir de facteurs moyens issus de sources publiques : "
            + "ordre de grandeur, pas une mesure. Les quantités sont déclarées, pas vérifiées.";

    private final ImpactFactorRepository repository;
    private final CategoryService categoryService;

    public ImpactService(ImpactFactorRepository repository, CategoryService categoryService) {
        this.repository = repository;
        this.categoryService = categoryService;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "impactFactors")
    public List<ImpactFactorResponse> findAll() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(ImpactFactor::getCategoryCode))
                .map(ImpactFactorResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ImpactFactorResponse findByCategory(String categoryCode) {
        String code = CategoryService.normalizeCode(categoryCode);
        return repository.findByCategoryCode(code).map(ImpactFactorResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun facteur d'impact pour la catégorie " + code));
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "impactFactors", allEntries = true),
            @CacheEvict(cacheNames = "guidance", allEntries = true)})
    public ImpactFactorResponse create(ImpactFactorRequest request) {
        String code = categoryService.requireActive(request.categoryCode()).getCode();
        if (repository.existsByCategoryCode(code)) {
            throw new ConflictException("La catégorie " + code + " a déjà des facteurs d'impact : modifiez-les");
        }
        return ImpactFactorResponse.from(repository.save(new ImpactFactor(code, request.co2PerKg(),
                request.energyPerKg(), request.waterPerKg(), request.source())));
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "impactFactors", allEntries = true),
            @CacheEvict(cacheNames = "guidance", allEntries = true)})
    public ImpactFactorResponse update(Long id, ImpactFactorRequest request) {
        ImpactFactor factor = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facteur d'impact " + id + " introuvable"));
        if (!factor.getCategoryCode().equals(CategoryService.normalizeCode(request.categoryCode()))) {
            throw new ConflictException("Un facteur d'impact ne change pas de catégorie");
        }
        factor.setCo2PerKg(request.co2PerKg());
        factor.setEnergyPerKg(request.energyPerKg());
        factor.setWaterPerKg(request.waterPerKg());
        factor.setSource(request.source());
        return ImpactFactorResponse.from(factor);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = "impactFactors", allEntries = true),
            @CacheEvict(cacheNames = "guidance", allEntries = true)})
    public void delete(Long id) {
        ImpactFactor factor = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facteur d'impact " + id + " introuvable"));
        repository.delete(factor);
    }

    /** CO2, énergie et eau économisés = quantité (kg) x facteur de la catégorie, ligne par ligne puis au total. */
    @Transactional(readOnly = true)
    public ImpactEstimateResponse estimate(ImpactEstimateRequest request) {
        Map<String, ImpactFactor> factors = repository.findAll().stream()
                .collect(Collectors.toMap(ImpactFactor::getCategoryCode, Function.identity()));

        List<ImpactEstimateResponse.LineResult> lines = new ArrayList<>();
        Set<String> withoutFactor = new LinkedHashSet<>();
        double co2 = 0, energy = 0, water = 0;

        for (ImpactEstimateRequest.Line line : request.lines()) {
            String code = CategoryService.normalizeCode(line.categoryCode());
            ImpactFactor factor = factors.get(code);
            if (factor == null) {
                withoutFactor.add(code);
                continue;
            }
            double kg = line.quantityKg();
            double lineCo2 = round(kg * factor.getCo2PerKg());
            double lineEnergy = round(kg * factor.getEnergyPerKg());
            double lineWater = round(kg * factor.getWaterPerKg());
            lines.add(new ImpactEstimateResponse.LineResult(code, kg, lineCo2, lineEnergy, lineWater, factor.getSource()));
            co2 += lineCo2;
            energy += lineEnergy;
            water += lineWater;
        }
        return new ImpactEstimateResponse(lines, round(co2), round(energy), round(water),
                List.copyOf(withoutFactor), DISCLAIMER);
    }

    static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
