package rs.ac.uns.ftn.dishcovery.services;

import rs.ac.uns.ftn.dishcovery.repositories.RecipeRepository;
import rs.ac.uns.ftn.dishcovery.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeDetailsResponse;
import rs.ac.uns.ftn.dishcovery.models.Recipe;
import rs.ac.uns.ftn.dishcovery.repositories.PantryRepository;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
public class RecipeDetailsService {

    private final RecipeRepository recipes;
    private final UserRepository users;
    private final RecipeDetailsMapper mapper;
    private final PantryRepository pantryRepository;

    public RecipeDetailsService(RecipeRepository recipes, UserRepository users, RecipeDetailsMapper mapper,
                                PantryRepository pantryRepository) {
        this.recipes = recipes;
        this.users = users;
        this.mapper = mapper;
        this.pantryRepository = pantryRepository;
    }

    @Transactional(readOnly = true)
    public RecipeDetailsResponse getById(UUID recipeId, UUID currentUserId) {
        Recipe recipe = recipes.findById(recipeId).orElse(null);
        if (recipe == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found");

        boolean liked = currentUserId != null && users.hasLikedRecipe(currentUserId, recipeId);

        Set<Long> pantryIngredientIds = currentUserId == null
                ? null
                : new HashSet<>(pantryRepository.findAvailableIngredientsIds(currentUserId));

        return mapper.toDetails(recipe, liked, pantryIngredientIds);
    }
}
