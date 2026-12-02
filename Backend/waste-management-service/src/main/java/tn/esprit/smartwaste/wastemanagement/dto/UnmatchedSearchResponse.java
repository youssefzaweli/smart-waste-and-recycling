package tn.esprit.smartwaste.wastemanagement.dto;

import tn.esprit.smartwaste.wastemanagement.entity.UnmatchedSearch;

import java.time.Instant;

public record UnmatchedSearchResponse(String query, int count, Instant lastSearchedAt) {

    public static UnmatchedSearchResponse from(UnmatchedSearch s) {
        return new UnmatchedSearchResponse(s.getLastRawQuery(), s.getSearchCount(), s.getLastSearchedAt());
    }
}
