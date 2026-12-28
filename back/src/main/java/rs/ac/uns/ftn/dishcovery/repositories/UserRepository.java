package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;

import rs.ac.uns.ftn.dishcovery.models.User;

import java.util.Optional;
import java.util.List;
import java.util.Collection;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    Optional<User> findByEmailOrUsername(String email, String username);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);

    @Query("""
        SELECT COUNT(recipeId)
        FROM User u
        JOIN u.likedRecipes recipeId
        WHERE u.id = :userId
        """)
    long countSavedRecipes(@Param("userId") UUID userId);

    @Query("SELECT l FROM User u JOIN u.likedRecipes l WHERE u.id = :userId AND l IN :ids")
    List<UUID> findLikedAmong(@Param("userId") UUID userId, @Param("ids") Collection<UUID> ids);

    @Query("SELECT l FROM User u JOIN u.likedRecipes l WHERE u.id = :userId")
    List<UUID> findLikedRecipeIds(@Param("userId") UUID userId);

    @Query("SELECT COUNT(l) > 0 FROM User u JOIN u.likedRecipes l WHERE u.id = :userId AND l = :recipeId")
    boolean hasLikedRecipe(@Param("userId") UUID userId, @Param("recipeId") UUID recipeId);

    @Modifying
    @Query(value = """
            INSERT INTO user_liked_recipe (user_id, recipe_id)
            SELECT CAST(:userId AS uuid), CAST(:recipeId AS uuid)
            WHERE NOT EXISTS (SELECT 1 FROM user_liked_recipe
                              WHERE user_id = CAST(:userId AS uuid) AND recipe_id = CAST(:recipeId AS uuid))
            """, nativeQuery = true)
    int insertLikeIfAbsent(@Param("userId") UUID userId, @Param("recipeId") UUID recipeId);

    @Modifying
    @Query(value = "DELETE FROM user_liked_recipe WHERE user_id = :userId AND recipe_id = :recipeId", nativeQuery = true)
    int removeLike(@Param("userId") UUID userId, @Param("recipeId") UUID recipeId);

    @Modifying
    @Query(value = "DELETE FROM user_liked_recipe WHERE recipe_id = :recipeId", nativeQuery = true)
    int removeRecipeLikes(@Param("recipeId") UUID recipeId);

    @Modifying
    @Query(value = """
            UPDATE users SET recently_viewed = array_remove(recently_viewed, CAST(:recipeId AS uuid))
            WHERE recently_viewed IS NOT NULL AND CAST(:recipeId AS uuid) = ANY(recently_viewed)
            """, nativeQuery = true)
    int removeRecipeFromHistory(@Param("recipeId") UUID recipeId);
}
