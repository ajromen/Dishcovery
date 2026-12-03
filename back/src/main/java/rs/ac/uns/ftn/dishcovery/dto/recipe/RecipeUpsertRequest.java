package rs.ac.uns.ftn.dishcovery.dto.recipe;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record RecipeUpsertRequest(
        @NotBlank @Size(max = 200) String name,
        @Size(max = 4000) String description,
        @NotNull @Min(1) @Max(1000) Integer portions,
        @Min(0) @Max(100000) Integer prepTime,
        @Size(max = 500) String prepVideo,
        @NotNull Long dishTypeId,
        List<Long> mealTypeIds,
        List<Long> dietIds,
        @Valid @Size(max = 100) List<RecipeIngredientRequest> ingredients,
        @Valid @Size(max = 50) List<RecipeStepRequest> steps,
        @NotEmpty @Size(max = 10) List<UUID> imageIds,
        @NotNull UUID coverImageId,
        String country,
        String region,
        String city,
        UUID originalRecipeId,
        @Size(max = 2000) String modifyDescription
) {
    public record RecipeIngredientRequest(
            @NotBlank @Size(max = 200) String name,
            @Size(max = 200) String brand,
            @PositiveOrZero Double quantity,
            Long unitId
    ) {
    }

    public record RecipeStepRequest(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 2000) String description,
            @NotNull Long preparationTypeId,
            @Min(1) @Max(100000) Integer duration,
            @Size(max = 5) List<UUID> photoIds
    ) {
    }
}
