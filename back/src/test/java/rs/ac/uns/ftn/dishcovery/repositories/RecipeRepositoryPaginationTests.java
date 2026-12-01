package rs.ac.uns.ftn.dishcovery.repositories;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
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

class RecipeRepositoryPaginationTests {
    private EntityManager entityManager;
    private RecipeRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        entityManager = mock(EntityManager.class);
        repository = new RecipeRepositoryImpl(entityManager);
    }

    @SuppressWarnings("unchecked")
    private void recipes(int count) {
        TypedQuery<Recipe> query = mock(TypedQuery.class);
        when(entityManager.createQuery(anyString(), eq(Recipe.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(IntStream.range(0, count)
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
        var page = repository.search(filters, null);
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
        var page = repository.search(filters, null);
        assertTrue(page.content().isEmpty());
        assertEquals(12, page.totalElements());
    }

    @Test
    void emptySearchHasZeroPages() {
        recipes(0);
        var page = repository.search(new RecipeSearchRequest(), null);
        assertEquals(0, page.totalPages());
        assertTrue(page.content().isEmpty());
    }

    @Test
    void rejectsInvalidPaginationBeforeQueryingDatabase() {
        var filters = new RecipeSearchRequest();
        filters.setPage(-1);
        assertThrows(IllegalArgumentException.class, () -> repository.search(filters, null));
        filters.setPage(0);
        for (int size : List.of(0, -1, 101)) {
            filters.setSize(size);
            assertThrows(IllegalArgumentException.class, () -> repository.search(filters, null));
        }
        verifyNoInteractions(entityManager);
    }

    @SuppressWarnings("unchecked")
    private TypedQuery<Recipe> ingredientRecipes() {
        TypedQuery<Recipe> query = mock(TypedQuery.class);
        when(entityManager.createQuery(anyString(), eq(Recipe.class))).thenReturn(query);
        Recipe first = recipe("First", 1L);
        Recipe second = recipe("Second", 1L, 2L);
        Recipe third = recipe("Third", 1L, 2L, 3L);
        when(query.getResultList()).thenReturn(List.of(first, second, third));
        return query;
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
        var page = repository.searchBySelectedIngredients(Set.of(1L), 1, 1, 1);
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
        var page = repository.searchBySelectedIngredients(Set.of(), 1, 0, 10);
        assertEquals(1, page.totalElements());
        assertEquals(1, page.content().getFirst().missingIngredientCount());
    }

    @SuppressWarnings("unchecked")
    @Test
    void pantrySearchUsesCurrentUserAndReturnsSameResultMetadata() {
        ingredientRecipes();
        UUID userId = UUID.randomUUID();
        TypedQuery<Long> pantry = mock(TypedQuery.class);
        when(entityManager.createQuery(anyString(), eq(Long.class))).thenReturn(pantry);
        when(pantry.setParameter("userId", userId)).thenReturn(pantry);
        when(pantry.getResultList()).thenReturn(List.of(1L));
        var page = repository.searchByOwnIngredients(userId, 0, 0, 10);
        assertEquals(1, page.totalElements());
        assertTrue(page.content().getFirst().ingredientsChecked());
        assertTrue(page.content().getFirst().canPrepare());
        assertEquals(0, page.content().getFirst().missingIngredientCount());
        verify(pantry).setParameter("userId", userId);
    }

    @Test
    void ingredientMethodsRejectInvalidInput() {
        assertThrows(IllegalArgumentException.class,
                () -> repository.searchBySelectedIngredients(null, 0, 0, 10));
        assertThrows(IllegalArgumentException.class,
                () -> repository.searchBySelectedIngredients(Set.of(), -1, 0, 10));
        assertThrows(IllegalArgumentException.class,
                () -> repository.searchBySelectedIngredients(Set.of(), 0, -1, 10));
        assertThrows(IllegalArgumentException.class,
                () -> repository.searchByOwnIngredients(null, 0, 0, 10));
        assertThrows(IllegalArgumentException.class,
                () -> repository.searchByOwnIngredients(UUID.randomUUID(), 0, 0, 0));
        verifyNoInteractions(entityManager);
    }

    @Test
    void combinedSearchConvertsUnitsAndKeepsAllFilters() {
        var query = ingredientRecipes();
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
        var page = repository.search(filters, null);
        assertEquals(1, page.totalElements());
        verify(query).setParameter("minTime", 10);
        verify(query).setParameter("maxTime", 120);
        verify(query).setParameter("name", "%pie%");
        verify(query).setParameter("dishTypes", Set.of(1L));
        verify(query).setParameter("diets", Set.of(2L));
        verify(query).setParameter("mealTypes", Set.of(3L));
        verify(query).setParameter("preparationTypes", Set.of(4L));
        verify(query).setParameter("allergens", Set.of(5L));
    }

    @Test
    void validatesTimeRangeAfterConvertingUnits() {
        var filters = new RecipeSearchRequest();
        filters.setMinPrepTime(2);
        filters.setMinPrepTimeUnit(PreparationTimeUnit.HOURS);
        filters.setMaxPrepTime(90);
        assertThrows(IllegalArgumentException.class, () -> repository.search(filters, null));
        filters.setMinPrepTime(Integer.MAX_VALUE);
        assertThrows(IllegalArgumentException.class, () -> repository.search(filters, null));
        verifyNoInteractions(entityManager);
    }
}
