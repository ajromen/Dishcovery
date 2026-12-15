package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.dishcovery.models.Allergen;
import rs.ac.uns.ftn.dishcovery.repositories.AllergenRepository;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class AllergenService {

    private final AllergenRepository allergenRepository;

    public AllergenService(AllergenRepository allergenRepository) {
        this.allergenRepository = allergenRepository;
    }

    public Allergen createAllergen(Allergen allergen) {
        if (allergen == null) throw new IllegalArgumentException("Allergen cannot be null.");
        if (allergen.getId() != null) throw new IllegalArgumentException("Id must be null when creating.");
        return allergenRepository.save(allergen);
    }

    public List<Allergen> getAllAllergens() {
        return allergenRepository.findAll();
    }

    public Allergen getAllergenById(Long id) {
        if (id == null) throw new IllegalArgumentException("Id can't be null.");
        return allergenRepository.findById(id).orElse(null);
    }

    public Allergen updateAllergen(Long id, Allergen allergen) {
        if (id == null || allergen == null) throw new IllegalArgumentException("Parameters can't be null.");
        Allergen existing = allergenRepository.findById(id).orElse(null);
        if (existing == null) {
            throw new NoSuchElementException("Requested entity was not found.");
        }
        existing.setName(allergen.getName());
        return allergenRepository.save(existing);
    }

    public void deleteAllergen(Long id) {
        if (id == null) throw new IllegalArgumentException("Id can't be null.");
        Allergen entity = allergenRepository.findById(id).orElse(null);
        if (entity == null) {
            throw new NoSuchElementException("Requested entity was not found.");
        }
        allergenRepository.deleteById(id);
    }
}
