package rs.ac.uns.ftn.dishcovery.dto.recipe;

import java.util.List;

public record RecipeCardPage(
        List<RecipeCardResponse> content,
        long totalElements,
        long totalPages,
        int page,
        int size
) {}