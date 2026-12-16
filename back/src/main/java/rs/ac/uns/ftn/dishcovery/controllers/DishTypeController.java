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
import rs.ac.uns.ftn.dishcovery.models.DishType;
import rs.ac.uns.ftn.dishcovery.services.DishTypeService;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/admin/dish-types")
public class DishTypeController {

    private final DishTypeService dishTypeService;

    public DishTypeController(DishTypeService dishTypeService) {
        this.dishTypeService = dishTypeService;
    }

    @GetMapping
    public ResponseEntity<List<AdminItemResponse>> getAllDishTypes() {
        List<DishType> entities = dishTypeService.getAllDishTypes();
        List<AdminItemResponse> dishTypes = new ArrayList<>();
        for (DishType dishType : entities) {
            dishTypes.add(toResponse(dishType));
        }
        return new ResponseEntity<>(dishTypes, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminItemResponse> getDishTypeById(@PathVariable("id") Long id) {
        DishType dishType = dishTypeService.getDishTypeById(id);
        if (dishType == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(toResponse(dishType), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<?> createDishType(@RequestBody DishType dishType) {
        try {
            DishType createdDishType = dishTypeService.createDishType(dishType);
            return new ResponseEntity<>(toResponse(createdDishType), HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDishType(
            @PathVariable("id") Long id,
            @RequestBody DishType dishType
    ) {
        try {
            DishType updated = dishTypeService.updateDishType(id, dishType);
            return new ResponseEntity<>(toResponse(updated), HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (NoSuchElementException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDishType(@PathVariable("id") Long id) {
        try {
            dishTypeService.deleteDishType(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (NoSuchElementException e) {
            return new ResponseEntity(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    private AdminItemResponse toResponse(DishType dishType) {
        return new AdminItemResponse(dishType.getId(), dishType.getName());
    }
}
