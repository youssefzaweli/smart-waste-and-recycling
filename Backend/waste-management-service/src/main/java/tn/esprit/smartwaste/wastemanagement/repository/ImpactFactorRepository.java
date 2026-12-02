package tn.esprit.smartwaste.wastemanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.smartwaste.wastemanagement.entity.ImpactFactor;

import java.util.Optional;

public interface ImpactFactorRepository extends JpaRepository<ImpactFactor, Long> {
    Optional<ImpactFactor> findByCategoryCode(String categoryCode);
    boolean existsByCategoryCode(String categoryCode);
}
