package rs.ac.uns.ftn.dishcovery.services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.dishcovery.dto.recipe.*;
import rs.ac.uns.ftn.dishcovery.models.*;
import rs.ac.uns.ftn.dishcovery.repositories.*;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class RecipeDiscussionService {
    private final RecipeInteractionRepository recipes;
    private final ReviewCommentRepository comments;
    private final UserRepository users;
    private final ImageService images;
    private final ReportContentService reportContent;
    private final RecipeRatingRepository ratings;

    @Transactional(readOnly = true)
    public List<CommentResponse> list(UUID recipeId, String order) {
        if (!recipes.existsById(recipeId)) throw notFound("Recipe not found");
        Sort.Direction direction = switch (order) {
            case "oldest" -> Sort.Direction.ASC;
            case "newest" -> Sort.Direction.DESC;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sort must be newest or oldest");
        };
        Map<UUID, Integer> authorRatings = new HashMap<>();
        ratings.findAllByRecipeId(recipeId).forEach(rating ->
                authorRatings.put(rating.getUser().getId(), rating.getValue()));
        return comments.findAllByRecipeId(recipeId, Sort.by(direction, "createdAt", "id"))
                .stream().map(comment -> toResponse(comment, authorRatings.get(comment.getAuthor().getId())))
                .toList();
    }

    @Transactional
    public CommentResponse create(UUID recipeId, UUID userId, CommentRequest request, List<MultipartFile> photos) {
        Recipe recipe = recipes.findById(recipeId).orElseThrow(() -> notFound("Recipe not found"));
        if (request.retainedImageIds() != null && !request.retainedImageIds().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Upload photos with the new comment");
        }
        ReviewComment comment = new ReviewComment();
        comment.setRecipe(recipe);
        comment.setAuthor(users.getReferenceById(userId));
        comment.setText(request.text().trim());
        if (request.parentId() != null) {
            comment.setRepliesTo(comments.findByIdAndRecipeId(request.parentId(), recipeId)
                    .orElseThrow(() -> notFound("Parent comment not found on this recipe")));
        }
        attachPhotos(comment, photos);
        return toResponse(comments.saveAndFlush(comment));
    }

    @Transactional
    public CommentResponse update(UUID recipeId, Long commentId, UUID userId,
                                  CommentRequest request, List<MultipartFile> photos) {
        ReviewComment comment = ownComment(recipeId, commentId, userId);
        Long parentId = comment.getRepliesTo() == null ? null : comment.getRepliesTo().getId();
        if (!Objects.equals(parentId, request.parentId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A comment cannot be moved to another thread");
        }
        Set<UUID> retained = new HashSet<>(request.retainedImageIds() == null ? List.of() : request.retainedImageIds());
        Set<UUID> attached = new HashSet<>();
        comment.getImages().forEach(image -> attached.add(image.getId()));
        if (!attached.containsAll(retained)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Photos must belong to this comment");
        }
        comment.getImages().stream().filter(image -> !retained.contains(image.getId()))
                .forEach(image -> reportContent.beforeImageDeletion(image.getId()));
        comment.getImages().removeIf(image -> !retained.contains(image.getId()));
        attachPhotos(comment, photos);
        comment.setText(request.text().trim());
        comment.setUpdatedAt(Instant.now());
        comments.flush();
        return toResponse(comment);
    }

    @Transactional
    public void delete(UUID recipeId, Long commentId, UUID userId) {
        ReviewComment comment = ownComment(recipeId, commentId, userId);
        // Keep the thread structure and other authors' replies when removing a comment.
        comment.setText("");
        comment.getImages().forEach(image -> reportContent.beforeImageDeletion(image.getId()));
        comment.getImages().clear();
        comment.setDeleted(true);
        comment.setUpdatedAt(Instant.now());
    }

    private ReviewComment ownComment(UUID recipeId, Long id, UUID userId) {
        ReviewComment comment = comments.findByIdAndRecipeId(id, recipeId)
                .orElseThrow(() -> notFound("Comment not found"));
        if (!comment.getAuthor().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only change your own comments");
        }
        if (comment.isDeleted()) throw notFound("Comment has been deleted");
        return comment;
    }

    private void attachPhotos(ReviewComment comment, List<MultipartFile> photos) {
        List<MultipartFile> files = photos == null ? List.of() : photos;
        if (comment.getImages().size() + files.size() > 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A comment can contain up to 6 photos");
        }
        for (MultipartFile file : files) {
            if (file.getSize() > 5 * 1024 * 1024) {
                throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Each photo must be at most 5 MB");
            }
            comment.getImages().add(images.store(file));
        }
    }

    private CommentResponse toResponse(ReviewComment comment) {
        Integer authorRating = ratings.findByRecipeIdAndUserId(comment.getRecipe().getId(), comment.getAuthor().getId())
                .map(RecipeRating::getValue).orElse(null);
        return toResponse(comment, authorRating);
    }

    private CommentResponse toResponse(ReviewComment comment, Integer authorRating) {
        return new CommentResponse(comment.getId(),
                comment.getRepliesTo() == null ? null : comment.getRepliesTo().getId(),
                comment.isDeleted() ? "" : comment.getText(), comment.getAuthor().getId(),
                comment.getAuthor().getUsername(), comment.isDeleted() ? null : authorRating, comment.getCreatedAt(), comment.getUpdatedAt(),
                comment.isDeleted(), comment.getImages().stream()
                        .map(image -> new CommentResponse.Photo(image.getId(), "/api/images/" + image.getId())).toList());
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
