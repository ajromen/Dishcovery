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
import rs.ac.uns.ftn.dishcovery.models.Diet;
import rs.ac.uns.ftn.dishcovery.services.DietService;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/admin/diets")
public class DietController {

    private final DietService dietService;

    public DietController(DietService dietService) {
        this.dietService = dietService;
    }

    @GetMapping
    public ResponseEntity<List<AdminItemResponse>> getAllDiets() {
        List<Diet> entities = dietService.getAllDiets();
        List<AdminItemResponse> diets = new ArrayList<>();
        for (Diet diet : entities) {
            diets.add(toResponse(diet));
        }
        return new ResponseEntity<>(diets, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminItemResponse> getDietById(@PathVariable("id") Long id) {
        Diet diet = dietService.getDietById(id);
        if (diet == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(toResponse(diet), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<?> createDiet(@RequestBody Diet diet) {
        try {
            Diet createdDiet = dietService.createDiet(diet);
            return new ResponseEntity<>(toResponse(createdDiet), HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateDiet(
            @PathVariable("id") Long id,
            @RequestBody Diet diet
    ) {
        try {
            Diet updated = dietService.updateDiet(id, diet);
            return new ResponseEntity<>(toResponse(updated), HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (NoSuchElementException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDiet(@PathVariable("id") Long id) {
        try {
            dietService.deleteDiet(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (NoSuchElementException e) {
            return new ResponseEntity(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    private AdminItemResponse toResponse(Diet diet) {
        return new AdminItemResponse(diet.getId(), diet.getName());
    }
}
