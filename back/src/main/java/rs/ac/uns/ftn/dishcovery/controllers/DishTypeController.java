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
import rs.ac.uns.ftn.dishcovery.models.DishType;
import rs.ac.uns.ftn.dishcovery.services.DishTypeService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/dish-types")
public class DishTypeController {

    private final DishTypeService dishTypeService;

    public DishTypeController(DishTypeService dishTypeService) {
        this.dishTypeService = dishTypeService;
    }

    @GetMapping
    public List<DishType> getAllDishTypes() {
        return dishTypeService.getAllDishTypes();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DishType> getDishTypeById(@PathVariable("id") Long id) {
        Optional<DishType> dishType = dishTypeService.getDishTypeById(id);
        if (dishType.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dishType.get());
    }

    @PostMapping
    public ResponseEntity<DishType> createDishType(@RequestBody DishType dishType) {
        DishType createdDishType = dishTypeService.createDishType(dishType);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdDishType);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DishType> updateDishType(
            @PathVariable("id") Long id,
            @RequestBody DishType dishType
    ) {
        Optional<DishType> updatedDishType = dishTypeService.updateDishType(id, dishType);
        if (updatedDishType.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedDishType.get());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDishType(@PathVariable("id") Long id) {
        dishTypeService.deleteDishType(id);
        return ResponseEntity.noContent().build();
    }
}
