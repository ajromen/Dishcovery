package rs.ac.uns.ftn.dishcovery.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.dishcovery.dto.shopping.AddShoppingListItemRequest;
import rs.ac.uns.ftn.dishcovery.dto.shopping.AddRecipeToShoppingListRequest;
import rs.ac.uns.ftn.dishcovery.dto.shopping.ShoppingListItemBoughtRequest;
import rs.ac.uns.ftn.dishcovery.dto.shopping.ShoppingListRequest;
import rs.ac.uns.ftn.dishcovery.dto.shopping.ShoppingListResponse;
import rs.ac.uns.ftn.dishcovery.dto.shopping.UpdateShoppingListItemRequest;
import rs.ac.uns.ftn.dishcovery.services.CurrentUserService;
import rs.ac.uns.ftn.dishcovery.services.ShoppingListService;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/shopping-lists")
public class ShoppingListController {

    private final ShoppingListService shoppingListService;
    private final CurrentUserService currentUserService;

    public ShoppingListController(
            ShoppingListService shoppingListService,
            CurrentUserService currentUserService
    ) {
        this.shoppingListService = shoppingListService;
        this.currentUserService = currentUserService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShoppingListResponse create(@Valid @RequestBody ShoppingListRequest request, Principal principal) {
        return shoppingListService.create(request, currentUserService.requireUserId(principal));
    }

    @PostMapping("/from-recipe")
    public ShoppingListResponse addFromRecipe(@Valid @RequestBody AddRecipeToShoppingListRequest request,
                                              Principal principal) {
        return shoppingListService.addFromRecipe(request, currentUserService.requireUserId(principal));
    }

    @GetMapping
    public List<ShoppingListResponse> findMyLists(@RequestParam(required = false) Boolean archived,
                                                 Principal principal) {
        return shoppingListService.findMyLists(currentUserService.requireUserId(principal), archived);
    }

    @GetMapping("/{listId}")
    public ShoppingListResponse findById(@PathVariable Long listId, Principal principal) {
        return shoppingListService.findById(listId, currentUserService.requireUserId(principal));
    }

    @PutMapping("/{listId}")
    public ShoppingListResponse update(@PathVariable Long listId,
                                       @Valid @RequestBody ShoppingListRequest request,
                                       Principal principal) {
        return shoppingListService.update(listId, request, currentUserService.requireUserId(principal));
    }

    @PostMapping("/{listId}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public ShoppingListResponse addItem(@PathVariable Long listId,
                                        @Valid @RequestBody AddShoppingListItemRequest request,
                                        Principal principal) {
        return shoppingListService.addItem(listId, request, currentUserService.requireUserId(principal));
    }

    @PutMapping("/{listId}/items/{itemId}")
    public ShoppingListResponse updateItem(@PathVariable Long listId, @PathVariable Long itemId,
                                           @Valid @RequestBody UpdateShoppingListItemRequest request,
                                           Principal principal) {
        return shoppingListService.updateItem(listId, itemId, request, currentUserService.requireUserId(principal));
    }

    @DeleteMapping("/{listId}/items/{itemId}")
    public ShoppingListResponse removeItem(@PathVariable Long listId, @PathVariable Long itemId,
                                           Principal principal) {
        return shoppingListService.removeItem(listId, itemId, currentUserService.requireUserId(principal));
    }

    @PatchMapping("/{listId}/items/{itemId}/bought")
    public ShoppingListResponse setItemBought(@PathVariable Long listId, @PathVariable Long itemId,
                                              @Valid @RequestBody ShoppingListItemBoughtRequest request,
                                              Principal principal) {
        return shoppingListService.setItemBought(listId, itemId, request, currentUserService.requireUserId(principal));
    }

    @PatchMapping("/{listId}/items/bought")
    public ShoppingListResponse markAllBought(@PathVariable Long listId, Principal principal) {
        return shoppingListService.markAllBought(listId, currentUserService.requireUserId(principal));
    }

    @PostMapping("/{listId}/copy")
    @ResponseStatus(HttpStatus.CREATED)
    public ShoppingListResponse copy(@PathVariable Long listId,
                                      @Valid @RequestBody ShoppingListRequest request,
                                      Principal principal) {
        return shoppingListService.copy(listId, request, currentUserService.requireUserId(principal));
    }

    @PatchMapping("/{listId}/reactivate")
    public ShoppingListResponse reactivate(@PathVariable Long listId, Principal principal) {
        return shoppingListService.reactivate(listId, currentUserService.requireUserId(principal));
    }

    @PatchMapping("/{listId}/archive")
    public ShoppingListResponse archive(@PathVariable Long listId, Principal principal) {
        return shoppingListService.archive(listId, currentUserService.requireUserId(principal));
    }
}
