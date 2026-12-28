package rs.ac.uns.ftn.dishcovery.services;

import rs.ac.uns.ftn.dishcovery.dto.RecipeMapPointResponse;
import rs.ac.uns.ftn.dishcovery.models.Location;
import rs.ac.uns.ftn.dishcovery.models.MealType;
import rs.ac.uns.ftn.dishcovery.models.RecipeIngredient;
import java.util.ArrayList;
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
    @Transactional(readOnly = true)
    public List<RecipeMapPointResponse> getPoints(UUID userId) {
        Set<Long> availableIngredientIds = getAvailableIngredientIds(userId);
        return getRecipes().stream().map(recipe -> toResponse(recipe, availableIngredientIds)).toList();
    }

    private RecipeMapPointResponse toResponse(Recipe recipe, Set<Long> availableIngredientIds) {
        Location location = recipe.getLocation();
        Location authorLocation = recipe.getAuthor().getLocation();
        boolean canPrepare = !recipe.getIngredients().isEmpty();
        for (RecipeIngredient item : recipe.getIngredients()) {
            if (!availableIngredientIds.contains(item.getIngredient().getId())) {
                canPrepare = false;
                break;
            }
        }

        List<String> mealTypeNames = new ArrayList<>();
        for (MealType mealType : recipe.getMealTypes()) {
            mealTypeNames.add(mealType.getName());
        }

        return new RecipeMapPointResponse(
                recipe.getId(),
                recipe.getName(),
                recipe.getCoverImage().getId(),
                recipe.getAuthor().getUsername(),
                recipe.getDishType().getName(),
                mealTypeNames,
                recipe.getPrepTime(),
                recipe.getRating(),
                recipe.getRateCount(),
                location != null ? location.getLatitude() : null,
                location != null ? location.getLongitude() : null,
                getLocationName(location),
                getCountryName(location),
                getRegionName(location),
                authorLocation != null ? authorLocation.getLatitude() : null,
                authorLocation != null ? authorLocation.getLongitude() : null,
                getLocationName(authorLocation),
                getCountryName(authorLocation),
                getRegionName(authorLocation),
                canPrepare
        );
    }

    private String getLocationName(Location location) {
        if (location == null) {
            return null;
        }
        String locationName = location.getCountry().getName();
        if (location.getCity() != null) {
            locationName = location.getCity().getName() + ", " + locationName;
        } else if (location.getRegion() != null) {
            locationName = location.getRegion().getName() + ", " + locationName;
        }
        return locationName;
    }

    private String getCountryName(Location location) {
        if (location == null) {
            return null;
        }
        return location.getCountry().getName();
    }

    private String getRegionName(Location location) {
        if (location == null || location.getRegion() == null) {
            return null;
        }
        return location.getRegion().getName();
    }
}
