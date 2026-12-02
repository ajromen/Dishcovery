package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.stereotype.Service;

import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeFiltersResponse;
import rs.ac.uns.ftn.dishcovery.repositories.RecipeFilterRepository;

@Service
public class RecipeFilterService {
    private final RecipeFilterRepository recipeFilterRepository;

    public RecipeFilterService(RecipeFilterRepository recipeFilterRepository){
        this.recipeFilterRepository=recipeFilterRepository;
    }

    public RecipeFiltersResponse getAllFilters(){
        return new RecipeFiltersResponse(
            recipeFilterRepository.findAllDishType(),
            recipeFilterRepository.findAllDiets(),
            recipeFilterRepository.findAllMeals(),
            recipeFilterRepository.findAllPreparationTypes(),
            recipeFilterRepository.findAllAllergens(),
            recipeFilterRepository.findAllMeasuringUnits()
        );
    }


}
