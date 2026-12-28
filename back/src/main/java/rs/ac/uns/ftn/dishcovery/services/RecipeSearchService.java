package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeSearchPage;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeSearchResult;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeSearchResult.MissingIngredient;
import rs.ac.uns.ftn.dishcovery.enums.PreparationTimeUnit;
import rs.ac.uns.ftn.dishcovery.models.Ingredient;
import rs.ac.uns.ftn.dishcovery.models.Recipe;
import rs.ac.uns.ftn.dishcovery.repositories.PantryRepository;
import rs.ac.uns.ftn.dishcovery.repositories.RecipeRepository;
import rs.ac.uns.ftn.dishcovery.repositories.specifications.RecipeSpecifications;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class RecipeSearchService {
    private final RecipeRepository recipeRepository;
    private final PantryRepository pantryRepository;

    public RecipeSearchService(RecipeRepository recipeRepository, PantryRepository pantryRepository) {
        this.recipeRepository = recipeRepository;
        this.pantryRepository = pantryRepository;
    }

    public RecipeSearchPage search(RecipeSearchRequest filters, UUID currentUserId) {
        validate(filters);
        Set<Long> availableIds = resolveAvailableIngredients(filters, currentUserId);
        boolean ingredientsChecked = availableIds != null;
        int maxMissing = filters.getMaxMissingIngredients() == null ? 0 : filters.getMaxMissingIngredients();
        List<Recipe> recipes = recipeRepository.findAll(RecipeSpecifications.matching(
                filters.getName(), toMinutes(filters.getMinPrepTime(), filters.getMinPrepTimeUnit()),
                toMinutes(filters.getMaxPrepTime(), filters.getMaxPrepTimeUnit()), filters.getDishTypeIds(),
                filters.getDietIds(), filters.getMealTypeIds(), filters.getPreparationTypeIds(),
                filters.getExcludedAllergenIds()), Sort.by("name", "id"));

        List<RecipeSearchResult> results = new ArrayList<>();
        for (Recipe recipe : recipes) {
            List<MissingIngredient> missing = ingredientsChecked ? missingIngredients(recipe, availableIds) : List.of();
            if (ingredientsChecked && missing.size() > maxMissing) continue;
            results.add(new RecipeSearchResult(
                    recipe.getId(), recipe.getName(), recipe.getPrepTime(), recipe.getRating(),
                    ingredientsChecked, ingredientsChecked ? missing.isEmpty() : null,
                    ingredientsChecked ? missing.size() : null, missing));
        }
        int page = filters.getPage();
        int size = filters.getSize();
        long total = results.size();
        int from = (int) Math.min((long) page * size, total);
        int to = (int) Math.min((long) from + size, total);
        return new RecipeSearchPage(List.copyOf(results.subList(from, to)), total,
                (total + size - 1) / size, page, size);
    }

    private List<MissingIngredient> missingIngredients(Recipe recipe, Set<Long> availableIds) {
        Map<Long, Ingredient> required = new LinkedHashMap<>();
        recipe.getIngredients().forEach(item -> required.putIfAbsent(item.getIngredient().getId(), item.getIngredient()));
        return required.values().stream()
                .filter(ingredient -> !availableIds.contains(ingredient.getId()))
                .map(ingredient -> new MissingIngredient(ingredient.getId(), ingredient.getName()))
                .toList();
    }

    public RecipeSearchPage searchBySelectedIngredients(Set<Long> ingredientIds, int maxMissing, int page, int size) {
        if (ingredientIds == null) {
            throw new IllegalArgumentException("Selected ingredients are required; use an empty set if none are available");
        }
        RecipeSearchRequest filters = ingredientFilters(maxMissing, page, size);
        filters.setAvailableIngredientIds(new HashSet<>(ingredientIds));
        return search(filters, null);
    }

    public RecipeSearchPage searchByOwnIngredients(UUID currentUserId, int maxMissing, int page, int size) {
        RecipeSearchRequest filters = ingredientFilters(maxMissing, page, size);
        filters.setUsePantry(true);
        return search(filters, currentUserId);
    }

    public RecipeSearchPage findByAuthor(UUID authorId, int page, int size) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Invalid page or size");
        }
        var result = recipeRepository.findByAuthor_Id(authorId, PageRequest.of(page, size, Sort.by("name", "id")));
        List<RecipeSearchResult> content = result.getContent().stream().map(recipe -> new RecipeSearchResult(
                recipe.getId(), recipe.getName(), recipe.getPrepTime(), recipe.getRating(),
                false, null, null, List.of())).toList();
        return new RecipeSearchPage(content, result.getTotalElements(), result.getTotalPages(), page, size);
    }

    private RecipeSearchRequest ingredientFilters(int maxMissing, int page, int size) {
        RecipeSearchRequest filters = new RecipeSearchRequest();
        filters.setMaxMissingIngredients(maxMissing);
        filters.setPage(page);
        filters.setSize(size);
        return filters;
    }

    private Set<Long> resolveAvailableIngredients(RecipeSearchRequest filters, UUID currentUserId) {
        if (!filters.isUsePantry()) {
            return filters.getAvailableIngredientIds() == null ? null : new HashSet<>(filters.getAvailableIngredientIds());
        }
        if (currentUserId == null) {
            throw new IllegalArgumentException("Potrebna je prijava za korišćenje evidencije.");
        }
        return new HashSet<>(pantryRepository.findAvailableIngredientsIds(currentUserId));
    }

    private void validate(RecipeSearchRequest filters) {
        if (filters == null) throw new IllegalArgumentException("Filters are mandatory");
        if (filters.getPage() < 0) throw new IllegalArgumentException("Page number cannot be negative");
        if (filters.getSize() < 1 || filters.getSize() > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }
        if (filters.isUsePantry() && filters.getAvailableIngredientIds() != null) {
            throw new IllegalArgumentException("Choose manual ingredients or pantry, not both");
        }
        Integer min = toMinutes(filters.getMinPrepTime(), filters.getMinPrepTimeUnit());
        Integer max = toMinutes(filters.getMaxPrepTime(), filters.getMaxPrepTimeUnit());
        if (min != null && max != null && min > max) {
            throw new IllegalArgumentException("Minimum preparation time cannot exceed maximum preparation time");
        }
        if (filters.getMaxMissingIngredients() != null && filters.getMaxMissingIngredients() < 0) {
            throw new IllegalArgumentException("Missing ingredient count cannot be negative");
        }
    }

    private Integer toMinutes(Integer value, PreparationTimeUnit unit) {
        if (value == null) return null;
        if (value < 0 || unit == null) {
            throw new IllegalArgumentException("Preparation time must be non-negative and have a unit");
        }
        try {
            return Math.multiplyExact(value, unit == PreparationTimeUnit.HOURS ? 60 : 1);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Preparation time is too large", exception);
        }
    }
}
