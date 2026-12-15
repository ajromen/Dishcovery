package rs.ac.uns.ftn.dishcovery.repositories;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.uns.ftn.dishcovery.models.Recipe;
import java.util.Optional;
import java.util.UUID;

public interface RecipeInteractionRepository extends JpaRepository<Recipe, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Recipe r WHERE r.id = :id")
    Optional<Recipe> findForRating(@Param("id") UUID id);
}
