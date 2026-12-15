package rs.ac.uns.ftn.dishcovery.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import rs.ac.uns.ftn.dishcovery.dto.recipe.*;
import rs.ac.uns.ftn.dishcovery.services.*;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/recipes/{recipeId}")
@RequiredArgsConstructor
public class RecipeInteractionController {
    private final RecipeRatingService ratings;
    private final RecipeDiscussionService discussion;
    private final CurrentUserService currentUser;

    @GetMapping("/rating")
    public RatingResponse rating(@PathVariable UUID recipeId, Principal principal) {
        return ratings.get(recipeId, currentUser.requireUserId(principal));
    }

    @PutMapping("/rating")
    public RatingResponse rate(@PathVariable UUID recipeId, @Valid @RequestBody RatingRequest request,
                               Principal principal) {
        return ratings.rate(recipeId, currentUser.requireUserId(principal), request.value());
    }

    @GetMapping("/comments")
    public List<CommentResponse> comments(@PathVariable UUID recipeId,
            @RequestParam(defaultValue = "newest") String sort) {
        return discussion.list(recipeId, sort);
    }

    @PostMapping(value = "/comments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse comment(@PathVariable UUID recipeId,
            @Valid @RequestPart("comment") CommentRequest request,
            @RequestPart(value = "photos", required = false) List<MultipartFile> photos,
            Principal principal) {
        return discussion.create(recipeId, currentUser.requireUserId(principal), request, photos);
    }

    @PutMapping(value = "/comments/{commentId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CommentResponse update(@PathVariable UUID recipeId, @PathVariable Long commentId,
            @Valid @RequestPart("comment") CommentRequest request,
            @RequestPart(value = "photos", required = false) List<MultipartFile> photos,
            Principal principal) {
        return discussion.update(recipeId, commentId, currentUser.requireUserId(principal), request, photos);
    }

    @DeleteMapping("/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID recipeId, @PathVariable Long commentId, Principal principal) {
        discussion.delete(recipeId, commentId, currentUser.requireUserId(principal));
    }
}
