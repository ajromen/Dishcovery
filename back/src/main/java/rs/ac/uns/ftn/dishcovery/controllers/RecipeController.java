package rs.ac.uns.ftn.dishcovery.controllers;

import java.security.Principal;
import rs.ac.uns.ftn.dishcovery.services.CurrentUserService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import rs.ac.uns.ftn.dishcovery.dto.IngredientSearchRequest;
import rs.ac.uns.ftn.dishcovery.dto.RecipeCardPage;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchPage;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.models.Recipe;
import rs.ac.uns.ftn.dishcovery.services.RecipeService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;



@RestController 
@RequestMapping ("/api/recipes")
public class RecipeController {
    public final RecipeService recipeService;
    private final CurrentUserService currentUserService;

    public RecipeController(RecipeService recipeService, CurrentUserService currentUserService){
        this.recipeService=recipeService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/search")
    public RecipeSearchPage search(@RequestBody RecipeSearchRequest filters, Principal principal) {
        return recipeService.search(filters, filters.isUsePantry()
                ? currentUserService.requireUserId(principal) : null);
    }

    @PostMapping("/search/ingredients")
    public RecipeSearchPage searchBySelectedIngredients(@RequestBody IngredientSearchRequest request) {

        return recipeService.searchBySelectedIngredients(request.ingredientIds(),request.maxMissing(),request.page(),request.size());
        
    }
    
    @GetMapping("/search/pantry")
    public RecipeSearchPage searchByOwnIngredients(@RequestParam(defaultValue = "0") int maxMissing,@RequestParam (defaultValue = "0"
        )int page, @RequestParam(defaultValue = "10") int size, Principal principal ) {
        return recipeService.searchByOwnIngredients(currentUserService.requireUserId(principal), maxMissing, page, size);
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
    
    
}
