package rs.ac.uns.ftn.dishcovery.repositories;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.models.Recipe;

import java.util.List;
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
}
