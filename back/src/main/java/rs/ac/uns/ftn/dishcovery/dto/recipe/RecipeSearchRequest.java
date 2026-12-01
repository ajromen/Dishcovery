package rs.ac.uns.ftn.dishcovery.dto.recipe;

import java.util.Set;

import lombok.Getter;
import lombok.Setter;
import rs.ac.uns.ftn.dishcovery.enums.PreparationTimeUnit;

@Getter 
@Setter 
public class RecipeSearchRequest {
    private String name;
    private Integer minPrepTime;
    private Integer maxPrepTime;
    private PreparationTimeUnit minPrepTimeUnit = PreparationTimeUnit.MINUTES;
    private PreparationTimeUnit maxPrepTimeUnit = PreparationTimeUnit.MINUTES;

    private Set<Long> dishTypeIds;
    private Set<Long>dietIds;
    private Set<Long> mealTypeIds;
    private Set<Long> preparationTypeIds;
    private Set<Long> excludedAllergenIds;

    private boolean usePantry;

    private Set<Long>availableIngredientIds;

    private Integer maxMissingIngredients=0;

    private int page=0;
    private int size=10;
}
