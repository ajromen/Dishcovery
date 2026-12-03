package rs.ac.uns.ftn.dishcovery.dto.recipe;
import rs.ac.uns.ftn.dishcovery.models.Diet;
import rs.ac.uns.ftn.dishcovery.models.DishType;
import rs.ac.uns.ftn.dishcovery.models.MealType;
import rs.ac.uns.ftn.dishcovery.models.PreparationType;
import rs.ac.uns.ftn.dishcovery.models.Allergen;
import rs.ac.uns.ftn.dishcovery.models.MeasuringUnit;

import java.util.List;

public record RecipeFiltersResponse (
    List<DishType> dishTypes,
    List<Diet> diets,
    List<MealType>mealTypes,
    List<PreparationType>preparationTypes,
    List<Allergen>allergens,
    List<MeasuringUnit>measuringUnits
    
){
    

}