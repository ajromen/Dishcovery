package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import rs.ac.uns.ftn.dishcovery.repositories.RecipeRepository;
import rs.ac.uns.ftn.dishcovery.repositories.PantryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.models.Recipe;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import rs.ac.uns.ftn.dishcovery.enums.PreparationTimeUnit;
import rs.ac.uns.ftn.dishcovery.models.Ingredient;
import rs.ac.uns.ftn.dishcovery.models.RecipeIngredient;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SuppressWarnings("unchecked")
class RecipeSearchServiceTests {
    private RecipeRepository recipes;
    private PantryRepository pantry;
    private RecipeSearchService service;

    @BeforeEach
    void setUp() {
        recipes = mock(RecipeRepository.class);
        pantry = mock(PantryRepository.class);
        service = new RecipeSearchService(recipes, pantry);
    }

    @SuppressWarnings("unchecked")
    private void recipes(int count) {
        when(recipes.findAll(any(Specification.class), any(Sort.class))).thenReturn(IntStream.range(0, count)
                .mapToObj(i -> {
                    Recipe recipe = new Recipe();
                    recipe.setName("Recipe " + i);
                    return recipe;
                }).toList());
    }

    @Test
    void returnsLastPageAndTotals() {
        recipes(12);
        var filters = new RecipeSearchRequest();
        filters.setPage(1);
        var page = service.search(filters, null);
        assertEquals(12, page.totalElements());
        assertEquals(2, page.totalPages());
        assertEquals(2, page.content().size());
        assertEquals("Recipe 10", page.content().getFirst().name());
    }

    @Test
    void returnsEmptyPageForVeryLargePageNumber() {
        recipes(12);
        var filters = new RecipeSearchRequest();
        filters.setPage(Integer.MAX_VALUE);
        var page = service.search(filters, null);
        assertTrue(page.content().isEmpty());
        assertEquals(12, page.totalElements());
    }

    @Test
    void emptySearchHasZeroPages() {
        recipes(0);
        var page = service.search(new RecipeSearchRequest(), null);
        assertEquals(0, page.totalPages());
        assertTrue(page.content().isEmpty());
    }

    @Test
    void rejectsInvalidPaginationBeforeQueryingDatabase() {
        var filters = new RecipeSearchRequest();
        filters.setPage(-1);
        assertThrows(IllegalArgumentException.class, () -> service.search(filters, null));
        filters.setPage(0);
        for (int size : List.of(0, -1, 101)) {
            filters.setSize(size);
            assertThrows(IllegalArgumentException.class, () -> service.search(filters, null));
        }
        verifyNoInteractions(recipes, pantry);
    }

    @SuppressWarnings("unchecked")
    private void ingredientRecipes() {
        Recipe first = recipe("First", 1L);
        Recipe second = recipe("Second", 1L, 2L);
        Recipe third = recipe("Third", 1L, 2L, 3L);
        when(recipes.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of(first, second, third));
    }

    private Recipe recipe(String name, Long... ingredientIds) {
        Recipe recipe = new Recipe();
        recipe.setName(name);
        for (Long id : ingredientIds) {
            Ingredient ingredient = new Ingredient();
            ingredient.setId(id);
            ingredient.setName("Ingredient " + id);
            RecipeIngredient item = new RecipeIngredient();
            item.setIngredient(ingredient);
            item.setRecipe(recipe);
            recipe.getIngredients().add(item);
        }
        return recipe;
    }

    @Test
    void manualSearchFiltersBeforePaginationAndReportsMissingIngredients() {
        ingredientRecipes();
        var page = service.searchBySelectedIngredients(Set.of(1L), 1, 1, 1);
        assertEquals(2, page.totalElements());
        assertEquals(2, page.totalPages());
        assertEquals("Second", page.content().getFirst().name());
        assertFalse(page.content().getFirst().canPrepare());
        assertEquals(1, page.content().getFirst().missingIngredientCount());
        assertEquals(2L, page.content().getFirst().missingIngredients().getFirst().id());
    }

    @Test
    void emptyManualSelectionCountsEveryIngredientAsMissing() {
        ingredientRecipes();
        var page = service.searchBySelectedIngredients(Set.of(), 1, 0, 10);
        assertEquals(1, page.totalElements());
        assertEquals(1, page.content().getFirst().missingIngredientCount());
    }

    @SuppressWarnings("unchecked")
    @Test
    void pantrySearchUsesCurrentUserAndReturnsSameResultMetadata() {
        ingredientRecipes();
        UUID userId = UUID.randomUUID();
        when(pantry.findAvailableIngredientsIds(userId)).thenReturn(List.of(1L));
        var page = service.searchByOwnIngredients(userId, 0, 0, 10);
        assertEquals(1, page.totalElements());
        assertTrue(page.content().getFirst().ingredientsChecked());
        assertTrue(page.content().getFirst().canPrepare());
        assertEquals(0, page.content().getFirst().missingIngredientCount());
        verify(pantry).findAvailableIngredientsIds(userId);
    }

    @Test
    void ingredientMethodsRejectInvalidInput() {
        assertThrows(IllegalArgumentException.class,
                () -> service.searchBySelectedIngredients(null, 0, 0, 10));
        assertThrows(IllegalArgumentException.class,
                () -> service.searchBySelectedIngredients(Set.of(), -1, 0, 10));
        assertThrows(IllegalArgumentException.class,
                () -> service.searchBySelectedIngredients(Set.of(), 0, -1, 10));
        assertThrows(IllegalArgumentException.class,
                () -> service.searchByOwnIngredients(null, 0, 0, 10));
        assertThrows(IllegalArgumentException.class,
                () -> service.searchByOwnIngredients(UUID.randomUUID(), 0, 0, 0));
        verifyNoInteractions(recipes, pantry);
    }

    @Test
    void combinedSearchConvertsUnitsAndKeepsAllFilters() {
        ingredientRecipes();
        var filters = new RecipeSearchRequest();
        filters.setName("Pie");
        filters.setMinPrepTime(10);
        filters.setMaxPrepTime(2);
        filters.setMaxPrepTimeUnit(PreparationTimeUnit.HOURS);
        filters.setDishTypeIds(Set.of(1L));
        filters.setDietIds(Set.of(2L));
        filters.setMealTypeIds(Set.of(3L));
        filters.setPreparationTypeIds(Set.of(4L));
        filters.setExcludedAllergenIds(Set.of(5L));
        filters.setAvailableIngredientIds(Set.of(1L));
        filters.setMaxMissingIngredients(0);
        var page = service.search(filters, null);
        assertEquals(1, page.totalElements());
        verify(recipes).findAll(any(Specification.class), eq(Sort.by("name", "id")));
    }

    @Test
    void validatesTimeRangeAfterConvertingUnits() {
        var filters = new RecipeSearchRequest();
        filters.setMinPrepTime(2);
        filters.setMinPrepTimeUnit(PreparationTimeUnit.HOURS);
        filters.setMaxPrepTime(90);
        assertThrows(IllegalArgumentException.class, () -> service.search(filters, null));
        filters.setMinPrepTime(Integer.MAX_VALUE);
        assertThrows(IllegalArgumentException.class, () -> service.search(filters, null));
        verifyNoInteractions(recipes, pantry);
    }
}
