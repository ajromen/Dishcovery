package rs.ac.uns.ftn.dishcovery.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.dishcovery.models.IngredientCategory;
import rs.ac.uns.ftn.dishcovery.services.IngredientCategoryService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/ingredient-categories")
public class IngredientCategoryController {

    private final IngredientCategoryService ingredientCategoryService;

    public IngredientCategoryController(IngredientCategoryService ingredientCategoryService) {
        this.ingredientCategoryService = ingredientCategoryService;
    }

    @GetMapping
    public List<IngredientCategory> getAllIngredientCategories() {
        return ingredientCategoryService.getAllIngredientCategories();
    }

    @GetMapping("/{id}")
    public ResponseEntity<IngredientCategory> getIngredientCategoryById(@PathVariable("id") Long id) {
        Optional<IngredientCategory> category = ingredientCategoryService.getIngredientCategoryById(id);
        if (category.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(category.get());
    }

    @PostMapping
    public ResponseEntity<IngredientCategory> createIngredientCategory(
            @RequestBody IngredientCategory category
    ) {
        IngredientCategory createdCategory = ingredientCategoryService.createIngredientCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCategory);
    }

    @PutMapping("/{id}")
    public ResponseEntity<IngredientCategory> updateIngredientCategory(
            @PathVariable("id") Long id,
            @RequestBody IngredientCategory category
    ) {
        Optional<IngredientCategory> updatedCategory =
                ingredientCategoryService.updateIngredientCategory(id, category);
        if (updatedCategory.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedCategory.get());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIngredientCategory(@PathVariable("id") Long id) {
        ingredientCategoryService.deleteIngredientCategory(id);
        return ResponseEntity.noContent().build();
    }
}
