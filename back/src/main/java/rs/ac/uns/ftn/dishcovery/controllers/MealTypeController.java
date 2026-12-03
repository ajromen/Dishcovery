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
import rs.ac.uns.ftn.dishcovery.models.MealType;
import rs.ac.uns.ftn.dishcovery.services.MealTypeService;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/admin/meal-types")
public class MealTypeController {

    private final MealTypeService mealTypeService;

    public MealTypeController(MealTypeService mealTypeService) {
        this.mealTypeService = mealTypeService;
    }

    @GetMapping
    public List<AdminItemResponse> getAllMealTypes() {
        return mealTypeService.getAllMealTypes().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminItemResponse> getMealTypeById(@PathVariable("id") Long id) {
        MealType mealType = mealTypeService.getMealTypeById(id);
        if (mealType == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(toResponse(mealType), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<?> createMealType(@RequestBody MealType mealType) {
        try {
            MealType createdMealType = mealTypeService.createMealType(mealType);
            return new ResponseEntity<>(toResponse(createdMealType), HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateMealType(
            @PathVariable("id") Long id,
            @RequestBody MealType mealType
    ) {
        try {
            MealType updated = mealTypeService.updateMealType(id, mealType);
            return new ResponseEntity<>(toResponse(updated), HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (NoSuchElementException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMealType(@PathVariable("id") Long id) {
        try {
            mealTypeService.deleteMealType(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (NoSuchElementException e) {
            return new ResponseEntity(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    private AdminItemResponse toResponse(MealType mealType) {
        return new AdminItemResponse(mealType.getId(), mealType.getName());
    }
}
