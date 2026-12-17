package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.dishcovery.enums.RequestType;
import rs.ac.uns.ftn.dishcovery.enums.ReviewStatus;
import rs.ac.uns.ftn.dishcovery.enums.UserRole;
import rs.ac.uns.ftn.dishcovery.models.Allergen;
import rs.ac.uns.ftn.dishcovery.models.AdditionRequest;
import rs.ac.uns.ftn.dishcovery.models.Diet;
import rs.ac.uns.ftn.dishcovery.models.DishType;
import rs.ac.uns.ftn.dishcovery.models.IngredientCategory;
import rs.ac.uns.ftn.dishcovery.models.MealType;
import rs.ac.uns.ftn.dishcovery.models.Notification;
import rs.ac.uns.ftn.dishcovery.models.PreparationType;
import rs.ac.uns.ftn.dishcovery.models.User;
import rs.ac.uns.ftn.dishcovery.repositories.AdditionRequestRepository;
import rs.ac.uns.ftn.dishcovery.repositories.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AdditionRequestService {

    private final AdditionRequestRepository additionRequestRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AllergenService allergenService;
    private final DietService dietService;
    private final DishTypeService dishTypeService;
    private final IngredientCategoryService ingredientCategoryService;
    private final MealTypeService mealTypeService;
    private final PreparationTypeService preparationTypeService;
    private final MeasuringUnitService measuringUnitService;

    public AdditionRequestService(
            AdditionRequestRepository additionRequestRepository,
            UserRepository userRepository,
            NotificationService notificationService,
            AllergenService allergenService,
            DietService dietService,
            DishTypeService dishTypeService,
            IngredientCategoryService ingredientCategoryService,
            MealTypeService mealTypeService,
            PreparationTypeService preparationTypeService,
            MeasuringUnitService measuringUnitService
    ) {
        this.additionRequestRepository = additionRequestRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.allergenService = allergenService;
        this.dietService = dietService;
        this.dishTypeService = dishTypeService;
        this.ingredientCategoryService = ingredientCategoryService;
        this.mealTypeService = mealTypeService;
        this.preparationTypeService = preparationTypeService;
        this.measuringUnitService = measuringUnitService;
    }

    public List<AdditionRequest> getPendingRequests() {
        return additionRequestRepository.findByStatusOrdered(ReviewStatus.NEW);
    }

    @Transactional
    public AdditionRequest createRequest(String proposedName, String explanation,
                                         RequestType requestType, UUID authorId) {
        if (proposedName == null) {
            throw new IllegalArgumentException("Proposed name can't be null.");
        }
        if (requestType == null) {
            throw new IllegalArgumentException("Request type is required.");
        }
        if (authorId == null) {
            throw new IllegalArgumentException("Author id can't be null.");
        }

        String name = proposedName.trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Proposed name is required.");
        }
        if (requestType == RequestType.MEASURING_UNIT && name.length() > 50) {
            throw new IllegalArgumentException("Measuring unit names can have at most 50 characters.");
        }

        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        AdditionRequest request = new AdditionRequest();
        request.setProposedName(name);
        request.setExplanation(trimToNull(explanation));
        request.setRequestType(requestType);
        request.setReviewStatus(ReviewStatus.NEW);
        request.setAuthor(author);

        AdditionRequest savedRequest = additionRequestRepository.save(request);

        for (User user : userRepository.findAll()) {
            if (user.getRole() != UserRole.ADMIN) continue;

            Notification notification = new Notification();
            notification.setUser(user);
            notification.setContent("New addition request: " + savedRequest.getProposedName() + ".");
            notification.setTargetPath("/admin/addition-requests");
            notificationService.createNotification(notification);
        }

        return savedRequest;
    }

    private static String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    @Transactional
    public Optional<AdditionRequest> approveRequest(Long requestId) {
        if (requestId == null) {
            throw new IllegalArgumentException("Request id can't be null.");
        }
        return additionRequestRepository.findById(requestId).map(request -> {
            ensurePending(request);
            createRequestedEntity(request);
            request.setReviewStatus(ReviewStatus.ACCEPTED);
            AdditionRequest savedRequest = additionRequestRepository.save(request);
            notifyAuthor(savedRequest, true);
            return savedRequest;
        });
    }

    @Transactional
    public Optional<AdditionRequest> rejectRequest(Long requestId) {
        if (requestId == null) {
            throw new IllegalArgumentException("Request id can't be null.");
        }
        return additionRequestRepository.findById(requestId).map(request -> {
            ensurePending(request);
            request.setReviewStatus(ReviewStatus.REJECTED);
            AdditionRequest savedRequest = additionRequestRepository.save(request);
            notifyAuthor(savedRequest, false);
            return savedRequest;
        });
    }

    private void notifyAuthor(AdditionRequest request, boolean approved) {
        Notification notification = new Notification();
        notification.setUser(request.getAuthor());
        notification.setContent("Your request to add " + request.getProposedName() + " was "
                + (approved ? "approved." : "rejected."));
        notification.setTargetPath("/recipe/new");
        notificationService.createNotification(notification);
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
            case MEASURING_UNIT -> measuringUnitService.createMeasuringUnit(proposedName);
        }
    }
}
