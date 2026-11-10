package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.dishcovery.models.Diet;
import rs.ac.uns.ftn.dishcovery.repositories.DietRepository;

import java.util.List;
import java.util.Optional;

@Service
public class DietService {

    private final DietRepository dietRepository;

    public DietService(DietRepository dietRepository) {
        this.dietRepository = dietRepository;
    }

    public List<Diet> getAllDiets() {
        return dietRepository.findAll();
    }

    public Optional<Diet> getDietById(Long id) {
        return dietRepository.findById(id);
    }

    public Diet createDiet(Diet diet) {
        return dietRepository.save(diet);
    }

    public Optional<Diet> updateDiet(Long id, Diet diet) {
        return dietRepository.findById(id).map(existingDiet -> {
            existingDiet.setName(diet.getName());
            return dietRepository.save(existingDiet);
        });
    }

    public void deleteDiet(Long id) {
        dietRepository.deleteById(id);
    }
}
