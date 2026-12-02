package rs.ac.uns.ftn.dishcovery.repositories;


import java.util.List;
import rs.ac.uns.ftn.dishcovery.models.DishType;
import rs.ac.uns.ftn.dishcovery.models.Allergen;
import rs.ac.uns.ftn.dishcovery.models.Diet;
import rs.ac.uns.ftn.dishcovery.models.MealType;
import rs.ac.uns.ftn.dishcovery.models.MeasuringUnit;
import rs.ac.uns.ftn.dishcovery.models.PreparationType;






public interface RecipeFilterRepository {
    List<DishType> findAllDishType ();
    List<Diet> findAllDiets();
    List<MealType>findAllMeals();
    List<PreparationType>findAllPreparationTypes();
    List<Allergen>findAllAllergens();
    List<MeasuringUnit> findAllMeasuringUnits();
}
