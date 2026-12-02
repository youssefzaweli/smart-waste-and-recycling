package tn.esprit.smartwaste.wastemanagement.dto;

import java.util.List;

public record ItemSearchResponse(String query, int count, List<ItemSearchResult> results) {
}
