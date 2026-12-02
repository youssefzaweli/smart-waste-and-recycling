package tn.esprit.smartwaste.wastemanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.smartwaste.wastemanagement.entity.ItemStatus;
import tn.esprit.smartwaste.wastemanagement.entity.WasteItem;

import java.util.List;

public interface WasteItemRepository extends JpaRepository<WasteItem, Long> {
    List<WasteItem> findByStatus(ItemStatus status);
    List<WasteItem> findByStatusNot(ItemStatus status);
    List<WasteItem> findByCategoryCodeAndStatus(String categoryCode, ItemStatus status);
}
