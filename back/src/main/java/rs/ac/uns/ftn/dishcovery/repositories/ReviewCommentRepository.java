package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import rs.ac.uns.ftn.dishcovery.models.ReviewComment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReviewCommentRepository extends JpaRepository<ReviewComment, Long> {
    @EntityGraph(attributePaths = {"author", "images"})
    List<ReviewComment> findAllByRecipeId(UUID recipeId, Sort sort);

    Optional<ReviewComment> findByIdAndRecipeId(Long id, UUID recipeId);

    @Query(value = """
            SELECT image_id FROM review_comment_image
            WHERE review_comment_id IN (SELECT id FROM review_comment WHERE recipe_id = :recipeId)
            """, nativeQuery = true)
    List<UUID> findImageIdsByRecipeId(@Param("recipeId") UUID recipeId);

    @Modifying
    @Query(value = """
            UPDATE review_comment SET replies_to_id = NULL
            WHERE replies_to_id IN (SELECT id FROM review_comment WHERE recipe_id = :recipeId)
            """, nativeQuery = true)
    int detachRepliesForRecipe(@Param("recipeId") UUID recipeId);

    @Modifying
    @Query(value = """
            DELETE FROM review_comment_image
            WHERE review_comment_id IN (SELECT id FROM review_comment WHERE recipe_id = :recipeId)
            """, nativeQuery = true)
    int deleteImageLinksForRecipe(@Param("recipeId") UUID recipeId);

    @Modifying
    @Query(value = "DELETE FROM review_comment WHERE recipe_id = :recipeId", nativeQuery = true)
    int deleteAllForRecipe(@Param("recipeId") UUID recipeId);
}
