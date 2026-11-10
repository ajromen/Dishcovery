package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.dishcovery.models.PreparationType;
import rs.ac.uns.ftn.dishcovery.repositories.PreparationTypeRepository;

import java.util.List;
import java.util.Optional;

@Service
public class PreparationTypeService {

    private final PreparationTypeRepository preparationTypeRepository;

    public PreparationTypeService(PreparationTypeRepository preparationTypeRepository) {
        this.preparationTypeRepository = preparationTypeRepository;
    }

    public List<PreparationType> getAllPreparationTypes() {
        return preparationTypeRepository.findAll();
    }

    public Optional<PreparationType> getPreparationTypeById(Long id) {
        return preparationTypeRepository.findById(id);
    }

    public PreparationType createPreparationType(PreparationType preparationType) {
        return preparationTypeRepository.save(preparationType);
    }

    public Optional<PreparationType> updatePreparationType(Long id, PreparationType preparationType) {
        return preparationTypeRepository.findById(id).map(existingPreparationType -> {
            existingPreparationType.setName(preparationType.getName());
            existingPreparationType.setTimeRequired(preparationType.isTimeRequired());
            return preparationTypeRepository.save(existingPreparationType);
        });
    }

    public void deletePreparationType(Long id) {
        preparationTypeRepository.deleteById(id);
    }
}
