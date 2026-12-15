package rs.ac.uns.ftn.dishcovery.dto.recipe;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CommentResponse(Long id, Long parentId, String text, UUID authorId,
        String username, Integer authorRating, Instant createdAt, Instant updatedAt, boolean deleted, List<Photo> photos) {
    public record Photo(UUID id, String url) {}
}
