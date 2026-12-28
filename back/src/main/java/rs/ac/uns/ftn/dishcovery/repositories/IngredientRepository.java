package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.uns.ftn.dishcovery.models.Ingredient;

import java.util.List;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    List<Ingredient> findByNameIgnoreCaseOrderById(String name);

    @EntityGraph(attributePaths = "category")
    @Query("SELECT i FROM Ingredient i WHERE LOWER(i.name) LIKE :pattern ESCAPE '!' ORDER BY i.name")
    List<Ingredient> findMatchingNames(@Param("pattern") String pattern, Pageable pageable);
}
