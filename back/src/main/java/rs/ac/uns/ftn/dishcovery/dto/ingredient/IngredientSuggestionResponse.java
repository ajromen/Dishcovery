package rs.ac.uns.ftn.dishcovery.dto.ingredient;

import rs.ac.uns.ftn.dishcovery.models.Ingredient;
import rs.ac.uns.ftn.dishcovery.models.IngredientCategory;

public record IngredientSuggestionResponse(
        Long id,
        String name,
        String brand,
        Long categoryId,
        String categoryName
) {
    public static IngredientSuggestionResponse from(Ingredient ingredient) {
        IngredientCategory category = ingredient.getCategory();
        return new IngredientSuggestionResponse(
                ingredient.getId(),
                ingredient.getName(),
                ingredient.getBrand(),
                category == null ? null : category.getId(),
                category == null ? null : category.getName()
        );
    }
}
