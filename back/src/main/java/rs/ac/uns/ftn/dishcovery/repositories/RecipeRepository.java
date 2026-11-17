package rs.ac.uns.ftn.dishcovery.repositories;

import java.util.List;
import java.util.UUID;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchPage;
import rs.ac.uns.ftn.dishcovery.models.Recipe;

public interface RecipeRepository {
    RecipeSearchPage search(RecipeSearchRequest filters, UUID currentUserId);
    List<Recipe>searcBySelectedIngredients(List<Long>ingredientsId,UUID curentUserId, int maxMissing);
    List<Recipe>searchByOwnIngredients(UUID currentUserId, int maxMissing);

}
