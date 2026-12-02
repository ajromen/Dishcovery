package rs.ac.uns.ftn.dishcovery.controllers;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.dishcovery.dto.pantry.IngredientSearchRequest;
import rs.ac.uns.ftn.dishcovery.dto.recipe.*;
import rs.ac.uns.ftn.dishcovery.services.CurrentUserService;
import rs.ac.uns.ftn.dishcovery.services.RecipeDetailsService;
import rs.ac.uns.ftn.dishcovery.services.RecipeEditorService;
import rs.ac.uns.ftn.dishcovery.services.RecipeService;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {
    private final RecipeService recipeService;
    private final CurrentUserService currentUserService;
    private final RecipeDetailsService detailsService;
    private final RecipeEditorService editorService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecipeDetailsResponse create(@Valid @RequestBody RecipeUpsertRequest request,
                                        Principal principal) {
        return editorService.create(request, currentUserService.requireUserId(principal));
    }

    @PutMapping("/{recipeId}")
    public RecipeDetailsResponse update(@PathVariable UUID recipeId,
                                        @Valid @RequestBody RecipeUpsertRequest request,
                                        Principal principal) {
        return editorService.update(recipeId, request, currentUserService.requireUserId(principal));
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

    @GetMapping("/{recipeId}")
    public RecipeDetailsResponse getById(@PathVariable UUID recipeId, Principal principal) {
        UUID userId = principal == null ? null : UUID.fromString(principal.getName());
        return detailsService.getById(recipeId, userId);
    }

    @DeleteMapping("/{recipeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID recipeId, Principal principal) {
        recipeService.deleteRecipe(recipeId, currentUserService.requireUserId(principal));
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