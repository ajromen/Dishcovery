package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.stereotype.Component;
import rs.ac.uns.ftn.dishcovery.dto.recipe.PantryMatchResponse;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeAuthorResponse;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeCardResponse;
import rs.ac.uns.ftn.dishcovery.dto.recipe.TagResponse;
import rs.ac.uns.ftn.dishcovery.dto.user.LocationResponse;
import rs.ac.uns.ftn.dishcovery.models.*;

import java.util.*;

import static java.util.Comparator.comparing;

@Component
public class RecipeCardMapper {

    private static final String IMAGE_URL = "/api/images/";

    public RecipeCardResponse toCard(Recipe r, boolean liked, Set<Long> missingIngredientIds) {
        return new RecipeCardResponse(
                r.getId(),
                r.getName(),
                IMAGE_URL + r.getCoverImage().getId(),
                r.getPrepTime(),
                r.getRating(),
                r.getRateCount(),
                r.getFavoriteCount() != null ? r.getFavoriteCount() : 0,
                liked,
                r.getPortions(),
                r.getDescription(),
                toLocation(r.getLocation()),
                r.getOriginalRecipe() != null,
                r.getOriginalRecipe() != null ? r.getOriginalRecipe().getId() : null,
                toAuthor(r.getAuthor()),
                toTags(r),
                missingIngredientIds != null ? toPantryMatch(r, missingIngredientIds) : null
        );
    }

    private RecipeAuthorResponse toAuthor(User a) {
        return new RecipeAuthorResponse(
                a.getId(),
                a.getUsername(),
                a.getProfilePicture() != null ? IMAGE_URL + a.getProfilePicture().getId() : null
        );
    }

    private LocationResponse toLocation(Location l) {
        if (l == null) return null;
        return new LocationResponse(
                l.getId(),
                l.getCountry().getName(),
                l.getRegion() != null ? l.getRegion().getName() : null,
                l.getCity() != null ? l.getCity().getName() : null
        );
    }

    private List<TagResponse> toTags(Recipe r) {
        List<TagResponse> tags = new ArrayList<>();

        DishType dt = r.getDishType();
        tags.add(new TagResponse(String.valueOf(dt.getId()), dt.getName(), "dishType"));

        r.getMealTypes().stream().sorted(comparing(MealType::getName))
                .forEach(m -> tags.add(new TagResponse(String.valueOf(m.getId()), m.getName(), "mealType")));

        r.getDiets().stream().sorted(comparing(Diet::getName))
                .forEach(d -> tags.add(new TagResponse(String.valueOf(d.getId()), d.getName(), "diet")));

        Map<Long, Allergen> allergens = new LinkedHashMap<>();
        for (RecipeIngredient ri : r.getIngredients())
            for (Allergen a : ri.getIngredient().getAllergens())
                allergens.putIfAbsent(a.getId(), a);
        allergens.values().stream().sorted(comparing(Allergen::getName))
                .forEach(a -> tags.add(new TagResponse(String.valueOf(a.getId()), a.getName(), "allergen")));

        return tags;
    }

    private PantryMatchResponse toPantryMatch(Recipe r, Set<Long> missingIds) {
        Map<Long, String> needed = new LinkedHashMap<>();
        for (RecipeIngredient ri : r.getIngredients())
            needed.putIfAbsent(ri.getIngredient().getId(), ri.getIngredient().getName());

        List<String> missing = needed.entrySet().stream()
                .filter(e -> missingIds.contains(e.getKey()))
                .map(Map.Entry::getValue)
                .toList();

        return new PantryMatchResponse(needed.size() - missing.size(), needed.size(), missing);
    }
}