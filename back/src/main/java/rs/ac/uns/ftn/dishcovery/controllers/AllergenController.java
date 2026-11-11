package rs.ac.uns.ftn.dishcovery.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import rs.ac.uns.ftn.dishcovery.models.Allergen;
import rs.ac.uns.ftn.dishcovery.services.AllergenService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/allergens")
public class AllergenController {

    private final AllergenService allergenService;

    public AllergenController(AllergenService allergenService) {
        this.allergenService = allergenService;
    }

    @GetMapping
    public List<Allergen> getAllAllergens() {
        return allergenService.getAllAllergens();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Allergen> getAllergenById(@PathVariable("id") Long id) {
        Optional<Allergen> allergen = allergenService.getAllergenById(id);
        if (allergen.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(allergen.get());
    }

    @PostMapping
    public ResponseEntity<Allergen> createAllergen(@RequestBody Allergen allergen) {
        Allergen createdAllergen = allergenService.createAllergen(allergen);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdAllergen);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Allergen> updateAllergen(
            @PathVariable("id") Long id,
            @RequestBody Allergen allergen
    ) {
        Optional<Allergen> updatedAllergen = allergenService.updateAllergen(id, allergen);
        if (updatedAllergen.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedAllergen.get());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAllergen(@PathVariable("id") Long id) {
        allergenService.deleteAllergen(id);
        return ResponseEntity.noContent().build();
    }
}
