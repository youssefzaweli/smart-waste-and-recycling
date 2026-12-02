package tn.esprit.smartwaste.wastemanagement.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.smartwaste.wastemanagement.dto.ItemResponse;
import tn.esprit.smartwaste.wastemanagement.entity.ItemStatus;
import tn.esprit.smartwaste.wastemanagement.repository.WasteItemRepository;

import java.util.List;

/**
 * Liste des objets publiés, gardée en cache pour la recherche.
 * Classe séparée volontairement : un @Cacheable appelé depuis la MÊME classe est ignoré par Spring.
 */
@Component
public class ItemCatalog {

    private final WasteItemRepository itemRepository;

    public ItemCatalog(WasteItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "itemCatalog")
    public List<ItemResponse> publishedItems() {
        return itemRepository.findByStatus(ItemStatus.PUBLISHED).stream().map(ItemResponse::from).toList();
    }
}
