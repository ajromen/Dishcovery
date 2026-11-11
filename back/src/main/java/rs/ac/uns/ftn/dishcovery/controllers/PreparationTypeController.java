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
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/preparation-types")
public class PreparationTypeController {

    private final PreparationTypeService preparationTypeService;

    public PreparationTypeController(PreparationTypeService preparationTypeService) {
        this.preparationTypeService = preparationTypeService;
    }

    @GetMapping
    public List<PreparationType> getAllPreparationTypes() {
        return preparationTypeService.getAllPreparationTypes();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PreparationType> getPreparationTypeById(@PathVariable("id") Long id) {
        Optional<PreparationType> preparationType = preparationTypeService.getPreparationTypeById(id);
        if (preparationType.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(preparationType.get());
    }

    @PostMapping
    public ResponseEntity<PreparationType> createPreparationType(
            @RequestBody PreparationType preparationType
    ) {
        PreparationType createdPreparationType = preparationTypeService.createPreparationType(preparationType);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPreparationType);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PreparationType> updatePreparationType(
            @PathVariable("id") Long id,
            @RequestBody PreparationType preparationType
    ) {
        Optional<PreparationType> updatedPreparationType =
                preparationTypeService.updatePreparationType(id, preparationType);
        if (updatedPreparationType.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedPreparationType.get());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePreparationType(@PathVariable("id") Long id) {
        preparationTypeService.deletePreparationType(id);
        return ResponseEntity.noContent().build();
    }
}
