package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.uns.ftn.dishcovery.models.Pantry;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PantryRepository extends JpaRepository<Pantry, Long> {
    @Query("""
            SELECT p FROM Pantry p
            JOIN FETCH p.ingredient
            LEFT JOIN FETCH p.unit
            WHERE p.user.id = :userId
            ORDER BY p.ingredient.name, p.id
            """)
    List<Pantry> findByUserId(@Param("userId") UUID userId);

    Optional<Pantry> findByIdAndUser_Id(Long id, UUID userId);

    @Query("""
            SELECT DISTINCT p.ingredient.id FROM Pantry p
            WHERE p.user.id = :userId AND (p.quantity IS NULL OR p.quantity > 0)
            """)
    List<Long> findAvailableIngredientsIds(@Param("userId") UUID userId);

    @Query("""
            SELECT COUNT(DISTINCT p.ingredient.id) FROM Pantry p
            WHERE p.user.id = :userId AND (p.quantity IS NULL OR p.quantity > 0)
            """)
    long countAvailableIngredients(@Param("userId") UUID userId);
}
