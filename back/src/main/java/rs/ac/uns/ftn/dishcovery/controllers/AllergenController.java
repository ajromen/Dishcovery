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
import rs.ac.uns.ftn.dishcovery.dto.admin.AdminItemResponse;
import org.springframework.web.bind.annotation.PutMapping;
import rs.ac.uns.ftn.dishcovery.models.Allergen;
import rs.ac.uns.ftn.dishcovery.services.AllergenService;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/admin/allergens")
public class AllergenController {

    private final AllergenService allergenService;

    public AllergenController(AllergenService allergenService) {
        this.allergenService = allergenService;
    }

    @GetMapping
    public ResponseEntity<List<AdminItemResponse>> getAllAllergens() {
        List<Allergen> entities = allergenService.getAllAllergens();
        List<AdminItemResponse> allergens = new ArrayList<>();
        for (Allergen allergen : entities) {
            allergens.add(toResponse(allergen));
        }
        return new ResponseEntity<>(allergens, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminItemResponse> getAllergenById(@PathVariable("id") Long id) {
        Allergen allergen = allergenService.getAllergenById(id);
        if (allergen == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(toResponse(allergen), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<?> createAllergen(@RequestBody Allergen allergen) {
        try {
            Allergen createdAllergen = allergenService.createAllergen(allergen);
            return new ResponseEntity<>(toResponse(createdAllergen), HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAllergen(
            @PathVariable("id") Long id,
            @RequestBody Allergen allergen
    ) {
        try {
            Allergen updated = allergenService.updateAllergen(id, allergen);
            return new ResponseEntity<>(toResponse(updated), HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (NoSuchElementException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAllergen(@PathVariable("id") Long id) {
        try {
            allergenService.deleteAllergen(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (NoSuchElementException e) {
            return new ResponseEntity(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    private AdminItemResponse toResponse(Allergen allergen) {
        return new AdminItemResponse(allergen.getId(), allergen.getName());
    }
}
