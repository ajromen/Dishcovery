package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.dishcovery.models.Ingredient;
import rs.ac.uns.ftn.dishcovery.repositories.IngredientRepository;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class IngredientService {
    private final IngredientRepository ingredientRepository;

    public IngredientService(IngredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    public List<Ingredient> getAllIngredients() {
        return ingredientRepository.findAll(Sort.by("name"));
    }

    public List<Ingredient> findByName(String name) {
        return ingredientRepository.findMatchingNames(namePattern(name), Pageable.unpaged());
    }

    public List<Ingredient> searchByName(String name, int limit) {
        if (limit < 1) throw new IllegalArgumentException("Ingredient limit must be positive");
        return ingredientRepository.findMatchingNames(namePattern(name), PageRequest.of(0, limit));
    }

    private String namePattern(String name) {
        String value = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        return "%" + value.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }
}
