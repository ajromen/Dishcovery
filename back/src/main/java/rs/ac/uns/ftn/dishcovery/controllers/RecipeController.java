package rs.ac.uns.ftn.dishcovery.controllers;

import java.security.Principal;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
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
    private final RecipeService recipeService;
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

    @GetMapping("/newest")
    public RecipeCardPage findNewest(@RequestParam (defaultValue = "0") int page, @RequestParam (defaultValue = "8") int size, Principal principal){
        UUID userId=currentUserService.requireUserId(principal);
        return recipeService.findNewest(page, size,userId);
    }

    @GetMapping("/popular")
    public RecipeCardPage findMostPopular(@RequestParam (defaultValue="0") int page, @RequestParam (defaultValue="8") int size, Principal principal){
        UUID userId=currentUserService.requireUserId(principal);
        return recipeService.findMostPopular(page, size, userId);
    }

    @GetMapping("/ready-to-cook")
    public RecipeCardPage findReadyToCook(@RequestParam (defaultValue = "0") int page, @RequestParam (defaultValue = "8") int size, Principal principal){
        UUID userId=currentUserService.requireUserId(principal);
        return recipeService.findReadyToCook(page, size, userId);
    }

    @GetMapping("/user/{userId}")
    public RecipeCardPage byUser(@PathVariable UUID userId,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "6") int size,
                                 Principal principal) {
        return recipeService.findByAuthor(userId, currentUserService.requireUserId(principal), page, size);
    }

    @GetMapping("/liked")
    public RecipeCardPage likedByCurrentUser(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size,
            Principal principal) {

        return recipeService.findLikedByUser(currentUserService.requireUserId(principal), page, size);
    }

    @GetMapping("/recently-viewed")
    public RecipeCardPage recentlyViewedByCurrentUser(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size,
            Principal principal) {

        return recipeService.findRecentlyViewedByUser(
                currentUserService.requireUserId(principal), page, size);
    }

    @PutMapping("/{recipeId}/like")
    public LikeResponse setLike(@PathVariable UUID recipeId, @RequestBody LikeRequest request,
                                Principal principal) {
        return recipeService.setLiked(currentUserService.requireUserId(principal), recipeId, request.liked());
    }

    @PostMapping("/{recipeId}/recently-viewed")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addRecentlyViewed(@PathVariable UUID recipeId, Principal principal) {
        recipeService.addRecentlyViewed(currentUserService.requireUserId(principal), recipeId);
    }

}
