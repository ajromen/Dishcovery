package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.dishcovery.models.PreparationType;
import rs.ac.uns.ftn.dishcovery.repositories.PreparationTypeRepository;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class PreparationTypeService {

    private final PreparationTypeRepository preparationTypeRepository;

    public PreparationTypeService(PreparationTypeRepository preparationTypeRepository) {
        this.preparationTypeRepository = preparationTypeRepository;
    }

    public List<PreparationType> getAllPreparationTypes() {
        return preparationTypeRepository.findAll();
    }

    public PreparationType getPreparationTypeById(Long id) {
        if (id == null) throw new IllegalArgumentException("Id can't be null.");
        return preparationTypeRepository.findById(id).orElse(null);
    }

    public PreparationType createPreparationType(PreparationType preparationType) {
        if (preparationType == null) throw new IllegalArgumentException("PreparationType cannot be null.");
        if (preparationType.getId() != null) throw new IllegalArgumentException("Id must be null when creating.");
        return preparationTypeRepository.save(preparationType);
    }

    public PreparationType updatePreparationType(Long id, PreparationType preparationType) {
        if (id == null || preparationType == null) throw new IllegalArgumentException("Parameters can't be null.");
        PreparationType existing = preparationTypeRepository.findById(id).orElse(null);
        if (existing == null) {
            throw new NoSuchElementException("Requested entity was not found.");
        }
        existing.setName(preparationType.getName());
        existing.setTimeRequired(preparationType.isTimeRequired());
        return preparationTypeRepository.save(existing);
    }

    public void deletePreparationType(Long id) {
        if (id == null) throw new IllegalArgumentException("Id can't be null.");
        PreparationType entity = preparationTypeRepository.findById(id).orElse(null);
        if (entity == null) {
            throw new NoSuchElementException("Requested entity was not found.");
        }
        preparationTypeRepository.deleteById(id);
    }
}
