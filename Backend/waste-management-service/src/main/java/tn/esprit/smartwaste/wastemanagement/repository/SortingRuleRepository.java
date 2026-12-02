package tn.esprit.smartwaste.wastemanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.smartwaste.wastemanagement.entity.SortingRule;

import java.util.List;

public interface SortingRuleRepository extends JpaRepository<SortingRule, Long> {
    List<SortingRule> findByItemIdOrderByPriorityAsc(Long itemId);
    boolean existsByItemIdAndPriority(Long itemId, int priority);
}
