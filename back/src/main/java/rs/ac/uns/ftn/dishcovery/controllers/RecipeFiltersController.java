package rs.ac.uns.ftn.dishcovery.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeFiltersResponse;
import rs.ac.uns.ftn.dishcovery.services.RecipeFilterService;
import org.springframework.web.bind.annotation.GetMapping;


@RestController 
@RequestMapping ("/api/recipe-filters")
public class RecipeFiltersController {
    private final RecipeFilterService recipeFilterService;

    public RecipeFiltersController(RecipeFilterService recipeFilterService){
        this.recipeFilterService=recipeFilterService;

    }

    
    @GetMapping 
    public RecipeFiltersResponse getAllFilters(){
        return recipeFilterService.getAllFilters();
    }


}
