package rs.ac.uns.ftn.dishcovery.dto.recipe;

import java.util.UUID;

public record LikeResponse(UUID userId, UUID recipeId, boolean liked, int favoritesCount) {}