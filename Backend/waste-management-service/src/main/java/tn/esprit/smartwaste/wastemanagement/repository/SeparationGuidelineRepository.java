package tn.esprit.smartwaste.wastemanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.smartwaste.wastemanagement.entity.SeparationGuideline;

import java.util.List;

public interface SeparationGuidelineRepository extends JpaRepository<SeparationGuideline, Long> {
    List<SeparationGuideline> findByCategoryCode(String categoryCode);
}
