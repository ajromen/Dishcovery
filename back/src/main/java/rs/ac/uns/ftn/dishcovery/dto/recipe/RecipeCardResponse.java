package rs.ac.uns.ftn.dishcovery.dto.recipe;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import rs.ac.uns.ftn.dishcovery.dto.user.LocationResponse;

import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RecipeCardResponse(
        UUID id,
        String name,
        String coverImage,
        Integer prepTime,
        double rating,
        int rateCount,
        int favoritesCount,
        boolean liked,
        int portions,
        String description,
        LocationResponse location,
        @JsonProperty("isRemix") boolean isRemix,
        UUID originalRecipeId,
        RecipeAuthorResponse author,
        List<TagResponse> tags,
        PantryMatchResponse pantry
) {}