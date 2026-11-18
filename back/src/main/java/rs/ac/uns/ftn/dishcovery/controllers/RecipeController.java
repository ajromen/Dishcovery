package rs.ac.uns.ftn.dishcovery.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import rs.ac.uns.ftn.dishcovery.dto.IngredientSearchRequest;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchPage;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.models.Recipe;
import rs.ac.uns.ftn.dishcovery.services.RecipeService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;



@RestController 
@RequestMapping ("/api/recipes")
public class RecipeController {
    public final RecipeService recipeService;

    public RecipeController(RecipeService recipeService){
        this.recipeService=recipeService;
    }

    @PostMapping("/search")
    public RecipeSearchPage search(@RequestBody RecipeSearchRequest filters) {
        return recipeService.search(filters, null);
    }

    @PostMapping("/search/ingredients")
    public RecipeSearchPage searchBySelectedIngredients(@RequestBody IngredientSearchRequest request) {

        return recipeService.searchBySelectedIngredients(request.ingredientIds(),request.maxMissing(),request.page(),request.size());
        
    }
    
    @GetMapping("/search/pantry")
    public RecipeSearchPage searchByOwnIngredients(@RequestParam(defaultValue = "0") int maxMissing,@RequestParam (defaultValue = "0"
        )int page, @RequestParam(defaultValue = "0") int size ) {
        return recipeService.searchByOwnIngredients(null, maxMissing, page, size);
    }
    
    
}
