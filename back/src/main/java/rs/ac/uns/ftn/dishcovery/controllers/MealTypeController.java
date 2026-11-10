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
import rs.ac.uns.ftn.dishcovery.models.MealType;
import rs.ac.uns.ftn.dishcovery.services.MealTypeService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/meal-types")
public class MealTypeController {

    private final MealTypeService mealTypeService;

    public MealTypeController(MealTypeService mealTypeService) {
        this.mealTypeService = mealTypeService;
    }

    @GetMapping
    public List<MealType> getAllMealTypes() {
        return mealTypeService.getAllMealTypes();
    }

    @GetMapping("/{id}")
    public ResponseEntity<MealType> getMealTypeById(@PathVariable("id") Long id) {
        Optional<MealType> mealType = mealTypeService.getMealTypeById(id);
        if (mealType.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(mealType.get());
    }

    @PostMapping
    public ResponseEntity<MealType> createMealType(@RequestBody MealType mealType) {
        MealType createdMealType = mealTypeService.createMealType(mealType);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdMealType);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MealType> updateMealType(
            @PathVariable("id") Long id,
            @RequestBody MealType mealType
    ) {
        Optional<MealType> updatedMealType = mealTypeService.updateMealType(id, mealType);
        if (updatedMealType.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedMealType.get());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMealType(@PathVariable("id") Long id) {
        mealTypeService.deleteMealType(id);
        return ResponseEntity.noContent().build();
    }
}
