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
import rs.ac.uns.ftn.dishcovery.models.PreparationType;
import rs.ac.uns.ftn.dishcovery.services.PreparationTypeService;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/admin/preparation-types")
public class PreparationTypeController {

    private final PreparationTypeService preparationTypeService;

    public PreparationTypeController(PreparationTypeService preparationTypeService) {
        this.preparationTypeService = preparationTypeService;
    }

    @GetMapping
    public ResponseEntity<List<PreparationType>> getAllPreparationTypes() {
        List<PreparationType> preparationTypes = preparationTypeService.getAllPreparationTypes();
        return new ResponseEntity<>(preparationTypes, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PreparationType> getPreparationTypeById(@PathVariable("id") Long id) {
        PreparationType preparationType = preparationTypeService.getPreparationTypeById(id);
        if (preparationType == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(preparationType, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<PreparationType> createPreparationType(
            @RequestBody PreparationType preparationType
    ) {
        try {
            PreparationType createdPreparationType = preparationTypeService.createPreparationType(preparationType);
            return new ResponseEntity<>(createdPreparationType, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<PreparationType> updatePreparationType(
            @PathVariable("id") Long id,
            @RequestBody PreparationType preparationType
    ) {
        try {
            PreparationType updated = preparationTypeService.updatePreparationType(id, preparationType);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (NoSuchElementException e) {
            return new ResponseEntity(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePreparationType(@PathVariable("id") Long id) {
        try {
            preparationTypeService.deletePreparationType(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (NoSuchElementException e) {
            return new ResponseEntity(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }
}
