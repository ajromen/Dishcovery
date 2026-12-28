package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.dishcovery.dto.shopping.AddShoppingListItemRequest;
import rs.ac.uns.ftn.dishcovery.dto.shopping.AddRecipeToShoppingListRequest;
import rs.ac.uns.ftn.dishcovery.dto.shopping.ShoppingListItemBoughtRequest;
import rs.ac.uns.ftn.dishcovery.dto.shopping.ShoppingListItemResponse;
import rs.ac.uns.ftn.dishcovery.dto.shopping.ShoppingListRequest;
import rs.ac.uns.ftn.dishcovery.dto.shopping.ShoppingListResponse;
import rs.ac.uns.ftn.dishcovery.dto.shopping.UpdateShoppingListItemRequest;
import rs.ac.uns.ftn.dishcovery.models.MeasuringUnit;
import rs.ac.uns.ftn.dishcovery.models.Recipe;
import rs.ac.uns.ftn.dishcovery.models.RecipeIngredient;
import rs.ac.uns.ftn.dishcovery.models.ShoppingList;
import rs.ac.uns.ftn.dishcovery.models.ShoppingListItem;
import rs.ac.uns.ftn.dishcovery.repositories.IngredientLookupRepository;
import rs.ac.uns.ftn.dishcovery.repositories.MeasuringUnitRepository;
import rs.ac.uns.ftn.dishcovery.repositories.ShoppingListItemRepository;
import rs.ac.uns.ftn.dishcovery.repositories.ShoppingListRepository;
import rs.ac.uns.ftn.dishcovery.repositories.UserRepository;
import rs.ac.uns.ftn.dishcovery.repositories.RecipeInteractionRepository;
import rs.ac.uns.ftn.dishcovery.repositories.PantryRepository;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.Set;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
public class ShoppingListService {

    private final ShoppingListRepository shoppingListRepository;
    private final UserRepository userRepository;
    private final ShoppingListItemRepository itemRepository;
    private final IngredientLookupRepository ingredientRepository;
    private final MeasuringUnitRepository unitRepository;
    private final ShoppingListReminderService reminderService;
    private final RecipeInteractionRepository recipeRepository;
    private final PantryRepository pantryRepository;

    public ShoppingListService(
            ShoppingListRepository shoppingListRepository,
            UserRepository userRepository,
            ShoppingListItemRepository itemRepository,
            IngredientLookupRepository ingredientRepository,
            MeasuringUnitRepository unitRepository,
            ShoppingListReminderService reminderService,
            RecipeInteractionRepository recipeRepository,
            PantryRepository pantryRepository
    ) {
        this.shoppingListRepository = shoppingListRepository;
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.ingredientRepository = ingredientRepository;
        this.unitRepository = unitRepository;
        this.reminderService = reminderService;
        this.recipeRepository = recipeRepository;
        this.pantryRepository = pantryRepository;
    }

    @Transactional
    public ShoppingListResponse create(ShoppingListRequest request, UUID currentUserId) {
        ShoppingList shoppingList = newList(request, currentUserId);

        shoppingListRepository.saveAndFlush(shoppingList);
        reminderService.sendIfDue(shoppingList.getId());
        return toResponse(shoppingList);
    }

    private ShoppingList newList(ShoppingListRequest request, UUID currentUserId) {
        ShoppingList shoppingList = new ShoppingList();
        applyListDetails(shoppingList, request);
        shoppingList.setArchived(false);
        shoppingList.setUser(userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")));
        return shoppingList;
    }

    @Transactional
    public ShoppingListResponse addFromRecipe(AddRecipeToShoppingListRequest request, UUID currentUserId) {
        if (request == null || request.recipeId() == null || request.selection() == null
                || request.portions() == null || request.portions() < 1 || request.portions() > 1000
                || !request.isTargetValid()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a recipe, portions and one shopping list destination");
        }
        Recipe recipe = recipeRepository.findById(request.recipeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found"));
        if (recipe.getPortions() == null || recipe.getPortions() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Recipe has an invalid number of portions");
        }
        List<RecipeIngredient> ingredients = selectedRecipeIngredients(recipe, request, currentUserId);
        double factor = (double) request.portions() / recipe.getPortions();
        for (RecipeIngredient ingredient : ingredients) {
            Double quantity = ingredient.getQuantity();
            if (quantity != null && (!Double.isFinite(quantity * factor) || quantity * factor <= 0)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Recipe contains an invalid quantity for " + ingredient.getIngredient().getName());
            }
        }

        ShoppingList shoppingList = request.listId() == null
                ? newList(request.newList(), currentUserId)
                : editableList(request.listId(), currentUserId);
        if (request.listId() == null) shoppingListRepository.save(shoppingList);
        List<ShoppingListItem> items = ingredients.stream().map(ingredient -> {
            ShoppingListItem item = new ShoppingListItem();
            item.setIngredient(ingredient.getIngredient());
            item.setQuantity(ingredient.getQuantity() == null ? null : ingredient.getQuantity() * factor);
            item.setUnit(ingredient.getUnit());
            item.setShoppingList(shoppingList);
            item.setBought(false);
            shoppingList.getItems().add(item);
            return item;
        }).toList();
        itemRepository.saveAllAndFlush(items);
        if (request.listId() == null) reminderService.sendIfDue(shoppingList.getId());
        return toResponse(shoppingList);
    }

    private List<RecipeIngredient> selectedRecipeIngredients(
            Recipe recipe, AddRecipeToShoppingListRequest request, UUID currentUserId
    ) {
        List<RecipeIngredient> ingredients;
        switch (request.selection()) {
            case ALL -> ingredients = recipe.getIngredients();
            case MISSING -> {
                Set<Long> available = new HashSet<>(pantryRepository.findAvailableIngredientsIds(currentUserId));
                ingredients = recipe.getIngredients().stream()
                        .filter(item -> !available.contains(item.getIngredient().getId())).toList();
            }
            case SELECTED -> {
                List<Long> ids = request.recipeIngredientIds();
                if (ids == null || ids.isEmpty() || ids.size() > 100
                        || ids.stream().anyMatch(id -> id == null || id <= 0)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select at least one recipe ingredient");
                }
                Set<Long> selectedIds = new HashSet<>(ids);
                ingredients = recipe.getIngredients().stream().filter(item -> selectedIds.contains(item.getId())).toList();
                if (ingredients.size() != selectedIds.size() || selectedIds.size() != ids.size()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected ingredients must belong to this recipe and must not be repeated");
                }
            }
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown ingredient selection");
        }
        if (ingredients.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    request.selection() == AddRecipeToShoppingListRequest.Selection.MISSING
                            ? "No ingredients are missing from your pantry" : "No recipe ingredients selected");
        }
        return ingredients;
    }

    @Transactional(readOnly = true)
    public List<ShoppingListResponse> findMyLists(UUID currentUserId, Boolean archived) {
        List<ShoppingList> shoppingLists = archived == null
                ? shoppingListRepository.findByUser_IdOrderByCreationTimeDescIdDesc(currentUserId)
                : shoppingListRepository.findOwnedByArchived(currentUserId, archived);
        return shoppingLists
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ShoppingListResponse findById(Long listId, UUID currentUserId) {
        return toResponse(ownedList(listId, currentUserId));
    }

    @Transactional
    public ShoppingListResponse update(Long listId, ShoppingListRequest request, UUID currentUserId) {
        ShoppingList shoppingList = editableList(listId, currentUserId);
        applyListDetails(shoppingList, request);
        archiveIfCompleted(shoppingList);
        shoppingListRepository.flush();
        reminderService.sendIfDue(shoppingList.getId());
        return toResponse(shoppingList);
    }

    private void applyListDetails(ShoppingList shoppingList, ShoppingListRequest request) {
        if (request == null || request.name() == null || request.name().isBlank()
                || request.name().length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A shopping list name of up to 255 characters is required"
            );
        }
        if (request.shoppingTime() != null && request.shoppingDate() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Shopping time requires a shopping date"
            );
        }
        LocalTime shoppingTime = request.shoppingTime() == null
                ? null : request.shoppingTime().truncatedTo(ChronoUnit.MINUTES);
        if (!Objects.equals(shoppingList.getShoppingDate(), request.shoppingDate())
                || !Objects.equals(shoppingList.getShoppingTime(), shoppingTime)) {
            shoppingList.setReminderSent(false);
        }
        shoppingList.setName(request.name().trim());
        shoppingList.setShoppingDate(request.shoppingDate());
        shoppingList.setShoppingTime(shoppingTime);
        shoppingList.setPermanentlyActive(Boolean.TRUE.equals(request.permanentlyActive()));
    }

    @Transactional
    public ShoppingListResponse addItem(
            Long listId, AddShoppingListItemRequest request, UUID currentUserId
    ) {
        ShoppingList shoppingList = editableList(listId, currentUserId);
        if (request == null || request.ingredientId() == null || request.ingredientId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid ingredient ID is required");
        }
        MeasuringUnit unit = requireQuantityAndUnit(request.quantity(), request.unitId());

        ShoppingListItem item = new ShoppingListItem();
        item.setIngredient(ingredientRepository.findById(request.ingredientId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ingredient not found")));
        item.setQuantity(request.quantity());
        item.setUnit(unit);
        item.setShoppingList(shoppingList);
        item.setBought(false);

        shoppingList.getItems().add(item);
        itemRepository.saveAndFlush(item);
        return toResponse(shoppingList);
    }

    @Transactional
    public ShoppingListResponse updateItem(
            Long listId, Long itemId, UpdateShoppingListItemRequest request, UUID currentUserId
    ) {
        ShoppingList shoppingList = editableList(listId, currentUserId);
        ShoppingListItem item = ownedItem(listId, itemId, currentUserId);
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Item details are required");
        }
        MeasuringUnit unit = requireQuantityAndUnit(request.quantity(), request.unitId());
        item.setQuantity(request.quantity());
        item.setUnit(unit);
        itemRepository.flush();
        return toResponse(shoppingList);
    }

    @Transactional
    public ShoppingListResponse removeItem(Long listId, Long itemId, UUID currentUserId) {
        ShoppingList shoppingList = editableList(listId, currentUserId);
        ShoppingListItem item = ownedItem(listId, itemId, currentUserId);
        shoppingList.getItems().remove(item);
        archiveIfCompleted(shoppingList);
        shoppingListRepository.flush();
        return toResponse(shoppingList);
    }

    @Transactional
    public ShoppingListResponse setItemBought(
            Long listId, Long itemId, ShoppingListItemBoughtRequest request, UUID currentUserId
    ) {
        if (request == null || request.bought() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bought status is required");
        }
        ShoppingList shoppingList = lockedOwnedList(listId, currentUserId);
        ShoppingListItem item = ownedItem(listId, itemId, currentUserId);
        boolean bought = request.bought();
        if (item.isBought() == bought) {
            return toResponse(shoppingList);
        }
        if (Boolean.TRUE.equals(shoppingList.getArchived()) && bought) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Archived shopping lists cannot be edited");
        }

        item.setBought(bought);
        if (!bought) {
            shoppingList.setArchived(false);
        }
        archiveIfCompleted(shoppingList);
        shoppingListRepository.flush();
        if (!bought) reminderService.sendIfDue(shoppingList.getId());
        return toResponse(shoppingList);
    }

    @Transactional
    public ShoppingListResponse markAllBought(Long listId, UUID currentUserId) {
        ShoppingList shoppingList = editableList(listId, currentUserId);
        shoppingList.getItems().forEach(item -> item.setBought(true));
        archiveIfCompleted(shoppingList);
        shoppingListRepository.flush();
        return toResponse(shoppingList);
    }

    @Transactional
    public ShoppingListResponse archive(Long listId, UUID currentUserId) {
        ShoppingList shoppingList = lockedOwnedList(listId, currentUserId);
        shoppingList.setArchived(true);
        shoppingListRepository.flush();
        return toResponse(shoppingList);
    }

    @Transactional
    public ShoppingListResponse copy(Long listId, ShoppingListRequest request, UUID currentUserId) {
        ShoppingList source = lockedOwnedList(listId, currentUserId);
        if (!Boolean.TRUE.equals(source.getArchived())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only archived shopping lists can be copied");
        }
        ShoppingList copy = newList(request, currentUserId);
        for (ShoppingListItem sourceItem : source.getItems()) {
            ShoppingListItem item = new ShoppingListItem();
            item.setIngredient(sourceItem.getIngredient());
            item.setQuantity(sourceItem.getQuantity());
            item.setUnit(sourceItem.getUnit());
            item.setBought(false);
            item.setShoppingList(copy);
            copy.getItems().add(item);
        }
        shoppingListRepository.saveAndFlush(copy);
        reminderService.sendIfDue(copy.getId());
        return toResponse(copy);
    }

    @Transactional
    public ShoppingListResponse reactivate(Long listId, UUID currentUserId) {
        ShoppingList shoppingList = lockedOwnedList(listId, currentUserId);
        if (!Boolean.TRUE.equals(shoppingList.getArchived())) {
            return toResponse(shoppingList);
        }
        shoppingList.setArchived(false);
        shoppingList.getItems().forEach(item -> item.setBought(false));
        shoppingList.setShoppingDate(null);
        shoppingList.setShoppingTime(null);
        shoppingList.setReminderSent(false);
        shoppingListRepository.flush();
        return toResponse(shoppingList);
    }

    private void archiveIfCompleted(ShoppingList shoppingList) {
        if (!shoppingList.isPermanentlyActive()
                && !shoppingList.getItems().isEmpty()
                && shoppingList.getItems().stream().allMatch(ShoppingListItem::isBought)) {
            shoppingList.setArchived(true);
        }
    }

    private ShoppingList editableList(Long listId, UUID currentUserId) {
        ShoppingList shoppingList = lockedOwnedList(listId, currentUserId);
        if (Boolean.TRUE.equals(shoppingList.getArchived())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Archived shopping lists cannot be edited");
        }
        return shoppingList;
    }

    private ShoppingList lockedOwnedList(Long listId, UUID currentUserId) {
        return shoppingListRepository.findOwnedForUpdate(listId, currentUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shopping list not found"));
    }

    private ShoppingListItem ownedItem(Long listId, Long itemId, UUID currentUserId) {
        return itemRepository.findByIdAndShoppingList_IdAndShoppingList_User_Id(itemId, listId, currentUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shopping list item not found"));
    }

    private MeasuringUnit requireQuantityAndUnit(Double quantity, Long unitId) {
        if (quantity == null || !Double.isFinite(quantity) || quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be a finite positive number");
        }
        if (unitId == null || unitId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid measuring unit ID is required");
        }
        return unitRepository.findById(unitId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Measuring unit not found"));
    }

    private ShoppingList ownedList(Long listId, UUID currentUserId) {
        return shoppingListRepository.findByIdAndUser_Id(listId, currentUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Shopping list not found"
                ));
    }

    private ShoppingListResponse toResponse(ShoppingList shoppingList) {
        return new ShoppingListResponse(
                shoppingList.getId(),
                shoppingList.getName(),
                shoppingList.getCreationTime(),
                shoppingList.getShoppingDate(),
                shoppingList.getShoppingTime(),
                shoppingList.isPermanentlyActive(),
                Boolean.TRUE.equals(shoppingList.getArchived()),
                shoppingList.getItems().stream().map(this::toItemResponse).toList()
        );
    }

    private ShoppingListItemResponse toItemResponse(ShoppingListItem item) {
        MeasuringUnit unit = item.getUnit();
        return new ShoppingListItemResponse(
                item.getId(),
                item.getIngredient().getId(),
                item.getIngredient().getName(),
                item.getQuantity(),
                unit == null ? null : unit.getId(),
                unit == null ? null : unit.getName(),
                unit == null ? null : unit.getAbbreviation(),
                item.isBought()
        );
    }
}
