package rs.ac.uns.ftn.dishcovery.dto.pantry;

import java.util.Set;

public record IngredientSearchRequest(Set<Long> ingredientIds,
    int maxMissing,
    int page,
    int size
) {
    
}
