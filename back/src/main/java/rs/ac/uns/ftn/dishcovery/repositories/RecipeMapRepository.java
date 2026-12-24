package rs.ac.uns.ftn.dishcovery.repositories;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import rs.ac.uns.ftn.dishcovery.models.Recipe;

public interface RecipeMapRepository extends JpaRepository<Recipe, UUID> {
    @Query("""
        SELECT DISTINCT r FROM Recipe r
        LEFT JOIN FETCH r.location l
        LEFT JOIN FETCH l.country
        LEFT JOIN FETCH l.city
        LEFT JOIN FETCH l.region
        JOIN FETCH r.author a
        LEFT JOIN FETCH a.location al
        LEFT JOIN FETCH al.country
        LEFT JOIN FETCH al.city
        LEFT JOIN FETCH al.region
        JOIN FETCH r.dishType
        JOIN FETCH r.coverImage
        LEFT JOIN FETCH r.mealTypes
        LEFT JOIN FETCH r.ingredients ri
        LEFT JOIN FETCH ri.ingredient
        WHERE (l.latitude BETWEEN -90 AND 90
        AND l.longitude BETWEEN -180 AND 180)
        OR (al.latitude BETWEEN -90 AND 90
        AND al.longitude BETWEEN -180 AND 180)
        ORDER BY r.name, r.id
        """)
    List<Recipe> findLocatedRecipes();
}
