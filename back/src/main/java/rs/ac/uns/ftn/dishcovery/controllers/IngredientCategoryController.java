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
import rs.ac.uns.ftn.dishcovery.dto.admin.AdminItemResponse;
import rs.ac.uns.ftn.dishcovery.models.IngredientCategory;
import rs.ac.uns.ftn.dishcovery.services.IngredientCategoryService;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/admin/ingredient-categories")
public class IngredientCategoryController {

    private final IngredientCategoryService ingredientCategoryService;

    public IngredientCategoryController(IngredientCategoryService ingredientCategoryService) {
        this.ingredientCategoryService = ingredientCategoryService;
    }

    @GetMapping
    public ResponseEntity<List<AdminItemResponse>> getAllIngredientCategories() {
        List<IngredientCategory> entities = ingredientCategoryService.getAllIngredientCategories();
        List<AdminItemResponse> categories = new ArrayList<>();
        for (IngredientCategory category : entities) {
            categories.add(toResponse(category));
        }
        return new ResponseEntity<>(categories, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminItemResponse> getIngredientCategoryById(@PathVariable("id") Long id) {
        IngredientCategory category = ingredientCategoryService.getIngredientCategoryById(id);
        if (category == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(toResponse(category), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<?> createIngredientCategory(
            @RequestBody IngredientCategory category
    ) {
        try {
            IngredientCategory createdCategory = ingredientCategoryService.createIngredientCategory(category);
            return new ResponseEntity<>(toResponse(createdCategory), HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateIngredientCategory(
            @PathVariable("id") Long id,
            @RequestBody IngredientCategory category
    ) {
        try {
            IngredientCategory updated = ingredientCategoryService.updateIngredientCategory(id, category);
            return new ResponseEntity<>(toResponse(updated), HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (NoSuchElementException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIngredientCategory(@PathVariable("id") Long id) {
        try {
            ingredientCategoryService.deleteIngredientCategory(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (NoSuchElementException e) {
            return new ResponseEntity(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    private AdminItemResponse toResponse(IngredientCategory category) {
        return new AdminItemResponse(category.getId(), category.getName());
    }
}
