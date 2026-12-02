package rs.ac.uns.ftn.dishcovery.services;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.dishcovery.dto.RecipeMapPointResponse;
import rs.ac.uns.ftn.dishcovery.models.Location;
import rs.ac.uns.ftn.dishcovery.models.Recipe;
import rs.ac.uns.ftn.dishcovery.models.RecipeIngredient;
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
    public List<RecipeMapPointResponse> getRecipes(UUID userId) {
        Set<Long> available = new HashSet<>(pantryRepository.findAvailableIngredientsIds(userId));
        List<RecipeMapPointResponse> points = new ArrayList<>();

        for (Recipe recipe : recipeRepository.findLocatedRecipes()) {
            // Incomplete recipes without ingredients are not ready to cook.
            boolean canPrepare = !recipe.getIngredients().isEmpty();
            for (RecipeIngredient item : recipe.getIngredients()) {
                if (!available.contains(item.getIngredient().getId())) {
                    canPrepare = false;
                    break;
                }
            }

            Location location = recipe.getLocation();
            String name = location.getCountry().getName();
            if (location.getCity() != null) {
                name = location.getCity().getName() + ", " + name;
            } else if (location.getRegion() != null) {
                name = location.getRegion().getName() + ", " + name;
            }

            points.add(new RecipeMapPointResponse(recipe.getId(), recipe.getName(),
                    location.getLatitude(), location.getLongitude(), name, canPrepare));
        }
        return points;
    }
}
