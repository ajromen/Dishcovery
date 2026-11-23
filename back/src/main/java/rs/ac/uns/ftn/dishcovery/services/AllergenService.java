package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.dishcovery.models.Allergen;
import rs.ac.uns.ftn.dishcovery.repositories.AllergenRepository;

import java.util.List;
import java.util.Optional;

@Service
public class AllergenService {

    private final AllergenRepository allergenRepository;

    public AllergenService(AllergenRepository allergenRepository) {
        this.allergenRepository = allergenRepository;
    }

    public Allergen createAllergen(Allergen allergen) {
        return allergenRepository.save(allergen);
    }

    public List<Allergen> getAllAllergens() {
        return allergenRepository.findAll();
    }

    public Optional<Allergen> getAllergenById(Long id) {
        return allergenRepository.findById(id);
    }

    public Optional<Allergen> updateAllergen(Long id, Allergen allergen) {
        return allergenRepository.findById(id).map(existingAllergen -> {
            existingAllergen.setName(allergen.getName());
            return allergenRepository.save(existingAllergen);
        });
    }

    public void deleteAllergen(Long id) {
        allergenRepository.deleteById(id);
    }
}
