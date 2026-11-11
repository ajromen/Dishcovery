package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.dishcovery.enums.ReviewStatus;
import rs.ac.uns.ftn.dishcovery.models.Allergen;
import rs.ac.uns.ftn.dishcovery.models.AdditionRequest;
import rs.ac.uns.ftn.dishcovery.models.Diet;
import rs.ac.uns.ftn.dishcovery.models.DishType;
import rs.ac.uns.ftn.dishcovery.models.IngredientCategory;
import rs.ac.uns.ftn.dishcovery.models.MealType;
import rs.ac.uns.ftn.dishcovery.models.PreparationType;
import rs.ac.uns.ftn.dishcovery.repositories.AdditionRequestRepository;

import java.util.List;
import java.util.Optional;

@Service
public class AdditionRequestService {

    private final AdditionRequestRepository additionRequestRepository;
    private final AllergenService allergenService;
    private final DietService dietService;
    private final DishTypeService dishTypeService;
    private final IngredientCategoryService ingredientCategoryService;
    private final MealTypeService mealTypeService;
    private final PreparationTypeService preparationTypeService;

    public AdditionRequestService(
            AdditionRequestRepository additionRequestRepository,
            AllergenService allergenService,
            DietService dietService,
            DishTypeService dishTypeService,
            IngredientCategoryService ingredientCategoryService,
            MealTypeService mealTypeService,
            PreparationTypeService preparationTypeService
    ) {
        this.additionRequestRepository = additionRequestRepository;
        this.allergenService = allergenService;
        this.dietService = dietService;
        this.dishTypeService = dishTypeService;
        this.ingredientCategoryService = ingredientCategoryService;
        this.mealTypeService = mealTypeService;
        this.preparationTypeService = preparationTypeService;
    }

    public List<AdditionRequest> getPendingRequests() {
        return additionRequestRepository.findByStatusOrdered(ReviewStatus.NEW);
    }

    @Transactional
    public Optional<AdditionRequest> approveRequest(Long requestId) {
        return additionRequestRepository.findById(requestId).map(request -> {
            ensurePending(request);
            createRequestedEntity(request);
            request.setReviewStatus(ReviewStatus.ACCEPTED);
            return additionRequestRepository.save(request);
        });
    }

    @Transactional
    public Optional<AdditionRequest> rejectRequest(Long requestId) {
        return additionRequestRepository.findById(requestId).map(request -> {
            ensurePending(request);
            request.setReviewStatus(ReviewStatus.REJECTED);
            return additionRequestRepository.save(request);
        });
    }

    private void ensurePending(AdditionRequest request) {
        if (request.getReviewStatus() != ReviewStatus.NEW) {
            throw new IllegalStateException("Only new addition requests can be reviewed.");
        }
    }

    private void createRequestedEntity(AdditionRequest request) {
        String proposedName = request.getProposedName();

        switch (request.getRequestType()) {
            case MEAL_TYPE -> {
                MealType mealType = new MealType();
                mealType.setName(proposedName);
                mealTypeService.createMealType(mealType);
            }
            case DISH_TYPE -> {
                DishType dishType = new DishType();
                dishType.setName(proposedName);
                dishTypeService.createDishType(dishType);
            }
            case PREPARATION_TYPE -> {
                PreparationType preparationType = new PreparationType();
                preparationType.setName(proposedName);
                preparationType.setTimeRequired(false);
                preparationTypeService.createPreparationType(preparationType);
            }
            case INGREDIENT_CATEGORY -> {
                IngredientCategory category = new IngredientCategory();
                category.setName(proposedName);
                ingredientCategoryService.createIngredientCategory(category);
            }
            case ALLERGEN -> {
                Allergen allergen = new Allergen();
                allergen.setName(proposedName);
                allergenService.createAllergen(allergen);
            }
            case DIET -> {
                Diet diet = new Diet();
                diet.setName(proposedName);
                dietService.createDiet(diet);
            }
            case MEASURING_UNIT -> throw new IllegalArgumentException(
                    "Measuring unit requests are not supported by this user story."
            );
        }
    }
}
