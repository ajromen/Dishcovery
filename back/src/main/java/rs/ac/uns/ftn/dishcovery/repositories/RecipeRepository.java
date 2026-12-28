package rs.ac.uns.ftn.dishcovery.repositories;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.uns.ftn.dishcovery.models.Recipe;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RecipeRepository extends JpaRepository<Recipe, UUID>, JpaSpecificationExecutor<Recipe> {
    Page<Recipe> findByAuthor_Id(UUID authorId, Pageable pageable);

    @Query("SELECT r FROM Recipe r ORDER BY r.createdAt DESC NULLS LAST, r.id ASC")
    List<Recipe> findNewest(Pageable pageable);

    @Query("""
            SELECT r FROM Recipe r
            ORDER BY (SELECT COUNT(u) FROM User u JOIN u.likedRecipes likedRecipeId
                      WHERE likedRecipeId = r.id) DESC,
                     r.createdAt DESC NULLS LAST, r.id ASC
            """)
    List<Recipe> findMostPopular(Pageable pageable);

    @Query("""
            SELECT r FROM Recipe r
            WHERE r.ingredients IS NOT EMPTY AND NOT EXISTS (
                SELECT ri.id FROM RecipeIngredient ri WHERE ri.recipe = r AND NOT EXISTS (
                    SELECT p.id FROM Pantry p WHERE p.user.id = :userId
                    AND p.ingredient = ri.ingredient AND (p.quantity IS NULL OR p.quantity > 0)))
            ORDER BY r.createdAt DESC NULLS LAST, r.id ASC
            """)
    List<Recipe> findReadyToCook(@Param("userId") UUID userId, Pageable pageable);

    @Query("""
            SELECT COUNT(r) FROM Recipe r
            WHERE r.ingredients IS NOT EMPTY AND NOT EXISTS (
                SELECT ri.id FROM RecipeIngredient ri WHERE ri.recipe = r AND NOT EXISTS (
                    SELECT p.id FROM Pantry p WHERE p.user.id = :userId
                    AND p.ingredient = ri.ingredient AND (p.quantity IS NULL OR p.quantity > 0)))
            """)
    long countReadyToCook(@Param("userId") UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Recipe r WHERE r.id = :id")
    Optional<Recipe> findForUpdate(@Param("id") UUID id);

    @Modifying
    @Query("UPDATE Recipe r SET r.originalRecipe = NULL WHERE r.originalRecipe.id = :recipeId")
    int detachRemixes(@Param("recipeId") UUID recipeId);

    @Modifying
    @Query(value = "DELETE FROM recipe_image WHERE recipe_id = :recipeId", nativeQuery = true)
    int deletePhotoLinks(@Param("recipeId") UUID recipeId);

    @Modifying
    @Query(value = "INSERT INTO recipe_image (recipe_id, image_id) VALUES (:recipeId, :imageId)", nativeQuery = true)
    int insertPhotoLink(@Param("recipeId") UUID recipeId, @Param("imageId") UUID imageId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "UPDATE recipe SET cover_image_id = :imageId WHERE id = :recipeId", nativeQuery = true)
    int updateCoverImage(@Param("recipeId") UUID recipeId, @Param("imageId") UUID imageId);
}
