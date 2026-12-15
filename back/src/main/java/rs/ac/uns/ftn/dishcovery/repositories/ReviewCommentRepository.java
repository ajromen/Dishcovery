package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.dishcovery.models.ReviewComment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReviewCommentRepository extends JpaRepository<ReviewComment, Long> {
    @EntityGraph(attributePaths = {"author", "images"})
    List<ReviewComment> findAllByRecipeId(UUID recipeId, Sort sort);

    Optional<ReviewComment> findByIdAndRecipeId(Long id, UUID recipeId);
}
