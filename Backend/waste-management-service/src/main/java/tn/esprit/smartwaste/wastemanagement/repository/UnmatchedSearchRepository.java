package tn.esprit.smartwaste.wastemanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.smartwaste.wastemanagement.entity.UnmatchedSearch;

import java.util.List;
import java.util.Optional;

public interface UnmatchedSearchRepository extends JpaRepository<UnmatchedSearch, Long> {
    Optional<UnmatchedSearch> findByNormalizedQuery(String normalizedQuery);
    List<UnmatchedSearch> findAllByOrderBySearchCountDesc();
}
