package rs.ac.uns.ftn.dishcovery.services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeFiltersResponse;
import rs.ac.uns.ftn.dishcovery.repositories.*;

@Service
@RequiredArgsConstructor
public class RecipeFilterService {
    private final DishTypeRepository dishTypes;
    private final DietRepository diets;
    private final MealTypeRepository mealTypes;
    private final PreparationTypeRepository preparationTypes;
    private final AllergenRepository allergens;
    private final MeasuringUnitRepository measuringUnits;

    @Transactional(readOnly = true)
    public RecipeFiltersResponse getAllFilters() {
        Sort sort = Sort.by("name");
        return new RecipeFiltersResponse(
                dishTypes.findAll(sort), diets.findAll(sort), mealTypes.findAll(sort),
                preparationTypes.findAll(sort), allergens.findAll(sort), measuringUnits.findAll(sort));
    }
}
