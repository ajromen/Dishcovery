package rs.ac.uns.ftn.dishcovery.repositories;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeSearchPage;
import rs.ac.uns.ftn.dishcovery.models.Recipe;

public interface RecipeRepository {
    RecipeSearchPage search(RecipeSearchRequest filters, UUID currentUserId);
    RecipeSearchPage searchBySelectedIngredients(Set<Long> ingredientsId, int maxMissing, int page, int size);
    RecipeSearchPage searchByOwnIngredients(UUID currentUserId, int maxMissing, int page, int size);
    RecipeSearchPage findByAuthor(UUID authorId, int page, int size);

    List<Recipe> findNewest(int page, int size);
    long countRecipes();
    Map<UUID, Long> findLikesCount(List<UUID> recipeIds);
    List<Recipe> findMostPopular(int page, int size);
    List<Recipe> findReadyToCook(UUID userId, int page, int size);
    long countReadyToCook(UUID userId);
}
