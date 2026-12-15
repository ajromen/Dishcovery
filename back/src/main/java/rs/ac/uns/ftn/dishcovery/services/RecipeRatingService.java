package rs.ac.uns.ftn.dishcovery.services;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.dishcovery.dto.recipe.*;
import rs.ac.uns.ftn.dishcovery.models.*;
import rs.ac.uns.ftn.dishcovery.repositories.*;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecipeRatingService {
    private final RecipeInteractionRepository recipes;
    private final RecipeRatingRepository ratings;
    private final UserRepository users;

    @Transactional(readOnly = true)
    public RatingResponse get(UUID recipeId, UUID userId) {
        Recipe recipe = recipes.findById(recipeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found"));
        Integer own = ratings.findByRecipeIdAndUserId(recipeId, userId)
                .map(RecipeRating::getValue).orElse(null);
        return new RatingResponse(recipe.getRating(), recipe.getRateCount(), own);
    }

    @Transactional
    public RatingResponse rate(UUID recipeId, UUID userId, int value) {
        // Serialize updates for this recipe so averages and first-time votes stay consistent.
        Recipe recipe = recipes.findForRating(recipeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found"));
        RecipeRating rating = ratings.findByRecipeIdAndUserId(recipeId, userId).orElseGet(() -> {
            RecipeRating created = new RecipeRating();
            created.setRecipe(recipe);
            created.setUser(users.getReferenceById(userId));
            return created;
        });
        rating.setValue(value);
        ratings.saveAndFlush(rating);
        RecipeRatingRepository.Summary summary = ratings.summarize(recipeId);
        double average = summary.getAverage() == null ? 0 : summary.getAverage();
        recipe.setRating(average);
        recipe.setRateCount(Math.toIntExact(summary.getCount()));
        return new RatingResponse(average, summary.getCount(), value);
    }
}
