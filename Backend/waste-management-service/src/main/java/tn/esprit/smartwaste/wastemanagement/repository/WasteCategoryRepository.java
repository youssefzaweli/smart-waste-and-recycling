package tn.esprit.smartwaste.wastemanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.smartwaste.wastemanagement.entity.CategoryStatus;
import tn.esprit.smartwaste.wastemanagement.entity.WasteCategory;

import java.util.List;
import java.util.Optional;

public interface WasteCategoryRepository extends JpaRepository<WasteCategory, Long> {
    Optional<WasteCategory> findByCode(String code);
    boolean existsByCode(String code);
    List<WasteCategory> findByStatusOrderByNameAsc(CategoryStatus status);
    List<WasteCategory> findAllByOrderByNameAsc();
}
