package rs.ac.uns.ftn.dishcovery.controllers;

import java.security.Principal;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.dishcovery.dto.pantry.IngredientSearchRequest;
import rs.ac.uns.ftn.dishcovery.dto.recipe.LikeRequest;
import rs.ac.uns.ftn.dishcovery.dto.recipe.LikeResponse;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeCardPage;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.services.CurrentUserService;
import rs.ac.uns.ftn.dishcovery.services.RecipeService;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {
    public final RecipeService recipeService;
    private final CurrentUserService currentUserService;

    public RecipeController(RecipeService recipeService, CurrentUserService currentUserService) {
        this.recipeService = recipeService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/search")
    public RecipeCardPage search(@RequestBody RecipeSearchRequest filters, Principal principal) {
        return recipeService.search(filters, currentUserService.requireUserId(principal));
    }

    @PostMapping("/search/ingredients")
    public RecipeCardPage searchBySelectedIngredients(@RequestBody IngredientSearchRequest request,
                                                      Principal principal) {
        return recipeService.searchBySelectedIngredients(request.ingredientIds(), request.maxMissing(),
                request.page(), request.size(), currentUserService.requireUserId(principal));
    }

    @GetMapping("/search/pantry")
    public RecipeCardPage searchByOwnIngredients(@RequestParam(defaultValue = "0") int maxMissing,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "10") int size,
                                                 Principal principal) {
        return recipeService.searchByOwnIngredients(currentUserService.requireUserId(principal),
                maxMissing, page, size);
    }

    @GetMapping("/user/{userId}")
    public RecipeCardPage byUser(@PathVariable UUID userId,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "6") int size,
                                 Principal principal) {
        return recipeService.findByAuthor(userId, UUID.fromString(principal.getName()), page, size);
    }

    @GetMapping("/liked")
    public RecipeCardPage likedByCurrentUser(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size,
            Principal principal) {

        return recipeService.findLikedByUser(currentUserService.requireUserId(principal), page, size);
    }

    @PutMapping("/{recipeId}/like")
    public LikeResponse setLike(@PathVariable UUID recipeId, @RequestBody LikeRequest request,
                                Principal principal) {
        return recipeService.setLiked(currentUserService.requireUserId(principal), recipeId, request.liked());
    }
}