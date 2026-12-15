package rs.ac.uns.ftn.dishcovery.controllers;

import java.security.Principal;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.dishcovery.dto.pantry.PantryEntryRequest;
import rs.ac.uns.ftn.dishcovery.dto.pantry.PantryEntryResponse;
import rs.ac.uns.ftn.dishcovery.services.CurrentUserService;
import rs.ac.uns.ftn.dishcovery.services.PantryService;

@RestController
@RequestMapping("/api/pantry")
public class PantryController {
    private final PantryService pantryService;
    private final CurrentUserService currentUserService;

    public PantryController(PantryService pantryService, CurrentUserService currentUserService) {
        this.pantryService = pantryService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/ingredients")
    public List<rs.ac.uns.ftn.dishcovery.dto.ingredient.IngredientSuggestionResponse> ingredients(
            @RequestParam(defaultValue = "") String name) {
        return pantryService.findIngredients(name);
    }

    @GetMapping
    public List<PantryEntryResponse> findAll(Principal principal) {
        return pantryService.findAll(currentUserService.requireUserId(principal));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PantryEntryResponse add(@Valid @RequestBody PantryEntryRequest request, Principal principal) {
        return pantryService.add(currentUserService.requireUserId(principal), request);
    }

    @PutMapping("/{id}")
    public PantryEntryResponse update(@PathVariable Long id,
            @Valid @RequestBody PantryEntryRequest request, Principal principal) {
        return pantryService.update(currentUserService.requireUserId(principal), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Principal principal) {
        pantryService.delete(currentUserService.requireUserId(principal), id);
    }
}
