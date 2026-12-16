package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.dishcovery.models.Diet;
import rs.ac.uns.ftn.dishcovery.repositories.DietRepository;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class DietService {

    private final DietRepository dietRepository;

    public DietService(DietRepository dietRepository) {
        this.dietRepository = dietRepository;
    }

    public List<Diet> getAllDiets() {
        return dietRepository.findAll();
    }

    public Diet getDietById(Long id) {
        if (id == null) throw new IllegalArgumentException("Id can't be null.");
        return dietRepository.findById(id).orElse(null);
    }

    public Diet createDiet(Diet diet) {
        if (diet == null) throw new IllegalArgumentException("Diet cannot be null.");
        if (diet.getId() != null) throw new IllegalArgumentException("Id must be null when creating.");
        return dietRepository.save(diet);
    }

    public Diet updateDiet(Long id, Diet diet) {
        if (id == null || diet == null) throw new IllegalArgumentException("Parameters can't be null.");
        Diet existing = dietRepository.findById(id).orElse(null);
        if (existing == null) {
            throw new NoSuchElementException("Requested entity was not found.");
        }
        existing.setName(diet.getName());
        return dietRepository.save(existing);
    }

    public void deleteDiet(Long id) {
        if (id == null) throw new IllegalArgumentException("Id can't be null.");
        Diet entity = dietRepository.findById(id).orElse(null);
        if (entity == null) {
            throw new NoSuchElementException("Requested entity was not found.");
        }
        dietRepository.deleteById(id);
    }
}
