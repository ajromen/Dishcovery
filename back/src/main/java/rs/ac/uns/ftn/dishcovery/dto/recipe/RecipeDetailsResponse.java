package rs.ac.uns.ftn.dishcovery.dto.recipe;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import rs.ac.uns.ftn.dishcovery.dto.user.LocationResponse;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RecipeDetailsResponse(
        UUID id,
        String name,
        String description,
        String coverImage,
        List<String> photos,
        String prepVideo,
        Integer prepTime,
        Integer cookingTime,
        int portions,
        double rating,
        int rateCount,
        int favoritesCount,
        boolean liked,
        Instant createdAt,
        RecipeAuthorResponse author,
        LocationResponse location,
        NamedRef dishType,
        List<TagResponse> tags,
        @JsonProperty("isRemix") boolean isRemix,
        OriginalRef originalRecipe,
        String modifyDescription,
        List<IngredientLine> ingredients,
        List<StepResponse> steps
) {
    public record NamedRef(String id, String name) {}

    public record OriginalRef(UUID id, String name) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record IngredientLine(
            Long id,
            String name,
            String brand,
            Double amount,
            String unit,
            Boolean inPantry
    ) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record StepResponse(
            int stepNumber,
            String title,
            String description,
            String preparationType,
            Integer duration,
            List<String> photos
    ) {}
}