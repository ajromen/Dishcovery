package rs.ac.uns.ftn.dishcovery.repositories;

import java.util.Set;
import java.util.UUID;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeSearchPage;

public interface RecipeRepository {
    RecipeSearchPage search(RecipeSearchRequest filters, UUID currentUserId);
    RecipeSearchPage searchBySelectedIngredients(Set<Long>ingredientsId, int maxMissing, int page, int size);
    RecipeSearchPage searchByOwnIngredients(UUID currentUserId, int maxMissing, int page, int size);
    RecipeSearchPage findByAuthor(UUID authorId, int page, int size);
}
