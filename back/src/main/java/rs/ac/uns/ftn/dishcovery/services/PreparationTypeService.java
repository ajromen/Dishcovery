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
        return preparationTypeRepository.findById(id).orElse(null);
    }

    public PreparationType createPreparationType(PreparationType preparationType) {
        if (preparationType == null) throw new IllegalArgumentException("PreparationType ne sme biti null.");
        if (preparationType.getId() != null) throw new IllegalArgumentException("Id mora biti null pri kreiranju.");
        return preparationTypeRepository.save(preparationType);
    }

    public PreparationType updatePreparationType(Long id, PreparationType preparationType) {
        if (preparationType == null) throw new IllegalArgumentException("PreparationType ne sme biti null.");
        PreparationType existing = preparationTypeRepository.findById(id).orElse(null);
        if (existing == null) {
            throw new NoSuchElementException("Trazeni entitet nije pronadjen.");
        }
        existing.setName(preparationType.getName());
        existing.setTimeRequired(preparationType.isTimeRequired());
        return preparationTypeRepository.save(existing);
    }

    public void deletePreparationType(Long id) {
        PreparationType entity = preparationTypeRepository.findById(id).orElse(null);
        if (entity == null) {
            throw new NoSuchElementException("Trazeni entitet nije pronadjen.");
        }
        preparationTypeRepository.deleteById(id);
    }
}
