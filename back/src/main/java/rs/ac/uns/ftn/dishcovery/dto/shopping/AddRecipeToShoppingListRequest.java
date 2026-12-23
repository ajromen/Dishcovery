package rs.ac.uns.ftn.dishcovery.dto.shopping;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record AddRecipeToShoppingListRequest(
        @NotNull UUID recipeId,
        @NotNull @Min(1) @Max(1000) Integer portions,
        @NotNull Selection selection,
        @Size(max = 100) List<@NotNull @Positive Long> recipeIngredientIds,
        @Positive Long listId,
        @Valid ShoppingListRequest newList
) {
    public enum Selection { SELECTED, MISSING, ALL }

    @AssertTrue(message = "Choose an existing list or provide a new list, but not both")
    public boolean isTargetValid() {
        return (listId != null) != (newList != null);
    }
}
