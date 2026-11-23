package rs.ac.uns.ftn.dishcovery.dto;

import java.util.Set;

public record IngredientSearchRequest(Set<Long> ingredientIds,
    int maxMissing,
    int page,
    int size
) {
    
}
