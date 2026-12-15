package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.uns.ftn.dishcovery.models.RecipeRating;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RecipeRatingRepository extends JpaRepository<RecipeRating, Long> {
    Optional<RecipeRating> findByRecipeIdAndUserId(UUID recipeId, UUID userId);

    List<RecipeRating> findAllByRecipeId(UUID recipeId);

    @Query("SELECT AVG(r.value) AS average, COUNT(r) AS count FROM RecipeRating r WHERE r.recipe.id = :recipeId")
    Summary summarize(@Param("recipeId") UUID recipeId);

    interface Summary {
        Double getAverage();
        long getCount();
    }
}
