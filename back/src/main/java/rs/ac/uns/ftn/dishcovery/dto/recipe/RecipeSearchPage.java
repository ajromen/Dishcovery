package rs.ac.uns.ftn.dishcovery.dto.recipe;

import java.util.List;

public record RecipeSearchPage(
        List<RecipeSearchResult> content,
        long totalElements,
        long totalPages,
        int page,
        int size
) {
}
