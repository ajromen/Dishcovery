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
import rs.ac.uns.ftn.dishcovery.models.Diet;
import rs.ac.uns.ftn.dishcovery.services.DietService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/diets")
public class DietController {

    private final DietService dietService;

    public DietController(DietService dietService) {
        this.dietService = dietService;
    }

    @GetMapping
    public List<Diet> getAllDiets() {
        return dietService.getAllDiets();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Diet> getDietById(@PathVariable("id") Long id) {
        Optional<Diet> diet = dietService.getDietById(id);
        if (diet.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(diet.get());
    }

    @PostMapping
    public ResponseEntity<Diet> createDiet(@RequestBody Diet diet) {
        Diet createdDiet = dietService.createDiet(diet);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdDiet);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Diet> updateDiet(
            @PathVariable("id") Long id,
            @RequestBody Diet diet
    ) {
        Optional<Diet> updatedDiet = dietService.updateDiet(id, diet);
        if (updatedDiet.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedDiet.get());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDiet(@PathVariable("id") Long id) {
        dietService.deleteDiet(id);
        return ResponseEntity.noContent().build();
    }
}
