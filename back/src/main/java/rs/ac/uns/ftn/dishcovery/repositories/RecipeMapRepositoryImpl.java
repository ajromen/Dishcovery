package rs.ac.uns.ftn.dishcovery.repositories;

import java.util.List;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import rs.ac.uns.ftn.dishcovery.models.Recipe;

@Repository
public class RecipeMapRepositoryImpl implements RecipeMapRepository {
    private final EntityManager entityManager;

    public RecipeMapRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<Recipe> findLocatedRecipes() {
        return entityManager.createQuery("""
                SELECT DISTINCT r FROM Recipe r
                JOIN FETCH r.location l
                JOIN FETCH l.country
                JOIN FETCH r.author
                JOIN FETCH r.dishType
                JOIN FETCH r.coverImage
                LEFT JOIN FETCH l.city
                LEFT JOIN FETCH l.region
                LEFT JOIN FETCH r.ingredients ri
                LEFT JOIN FETCH ri.ingredient
                WHERE l.latitude BETWEEN -90 AND 90
                AND l.longitude BETWEEN -180 AND 180
                ORDER BY r.name, r.id
                """, Recipe.class).getResultList();
    }
}
