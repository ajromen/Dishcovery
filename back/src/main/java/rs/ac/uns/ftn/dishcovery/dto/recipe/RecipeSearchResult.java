package rs.ac.uns.ftn.dishcovery.dto.recipe;

import java.util.List;
import java.util.UUID;

public record RecipeSearchResult(
        UUID id,
        String name,
        Integer prepTime,
        Double rating,
        boolean ingredientsChecked,
        Boolean canPrepare,
        Integer missingIngredientCount,
        List<MissingIngredient> missingIngredients
) {
    public record MissingIngredient(Long id, String name) {
    }
}