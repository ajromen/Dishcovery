package rs.ac.uns.ftn.dishcovery.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import rs.ac.uns.ftn.dishcovery.dto.ingredient.IngredientSuggestionResponse;
import rs.ac.uns.ftn.dishcovery.models.Ingredient;
import rs.ac.uns.ftn.dishcovery.services.IngredientService;


@RestController 
@RequestMapping("/api/ingredients")
public class IngredientController {
    public final IngredientService ingredientService;
    public  IngredientController(IngredientService ingredientService){
        this.ingredientService=ingredientService;
    }

    @GetMapping(params = "!name")
    public List<Ingredient>getAllIngredients(){
        return ingredientService.getAllIngredients();
    }

    @GetMapping(params = "name")
    public List<IngredientSuggestionResponse> findByName(@RequestParam String name) {
        return ingredientService.searchByName(name, 12).stream()
                .map(IngredientSuggestionResponse::from)
                .toList();
    }
    
    
}
