package rs.ac.uns.ftn.dishcovery.services;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.dishcovery.models.Recipe;
import rs.ac.uns.ftn.dishcovery.repositories.PantryRepository;
import rs.ac.uns.ftn.dishcovery.repositories.RecipeMapRepository;

@Service
public class RecipeMapService {
    private final RecipeMapRepository recipeRepository;
    private final PantryRepository pantryRepository;

    public RecipeMapService(RecipeMapRepository recipeRepository, PantryRepository pantryRepository) {
        this.recipeRepository = recipeRepository;
        this.pantryRepository = pantryRepository;
    }

    @Transactional(readOnly = true)
    public List<Recipe> getRecipes() {
        return recipeRepository.findLocatedRecipes();
    }

    @Transactional(readOnly = true)
    public Set<Long> getAvailableIngredientIds(UUID userId) {
        return new HashSet<>(pantryRepository.findAvailableIngredientsIds(userId));
    }
}
