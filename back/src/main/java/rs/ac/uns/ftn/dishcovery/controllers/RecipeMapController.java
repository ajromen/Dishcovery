package rs.ac.uns.ftn.dishcovery.controllers;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.dishcovery.dto.RecipeMapPointResponse;
import rs.ac.uns.ftn.dishcovery.models.Location;
import rs.ac.uns.ftn.dishcovery.models.MealType;
import rs.ac.uns.ftn.dishcovery.models.RecipeIngredient;
import rs.ac.uns.ftn.dishcovery.models.Recipe;
import rs.ac.uns.ftn.dishcovery.services.CurrentUserService;
import rs.ac.uns.ftn.dishcovery.services.RecipeMapService;

@RestController
@RequestMapping("/api/home/map")
public class RecipeMapController {
    private final RecipeMapService mapService;
    private final CurrentUserService currentUserService;

    public RecipeMapController(RecipeMapService mapService, CurrentUserService currentUserService) {
        this.mapService = mapService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public ResponseEntity<List<RecipeMapPointResponse>> getRecipes(Principal principal) {
        Set<Long> availableIngredientIds = mapService.getAvailableIngredientIds(
                currentUserService.requireUserId(principal));
        List<Recipe> recipes = mapService.getRecipes();
        List<RecipeMapPointResponse> points = new ArrayList<>();

        for (Recipe recipe : recipes) {
            points.add(toResponse(recipe, availableIngredientIds));
        }
        return new ResponseEntity<>(points, HttpStatus.OK);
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
