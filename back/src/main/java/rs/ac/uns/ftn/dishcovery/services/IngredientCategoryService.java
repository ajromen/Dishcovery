package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.dishcovery.models.IngredientCategory;
import rs.ac.uns.ftn.dishcovery.repositories.IngredientCategoryRepository;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class IngredientCategoryService {

    private final IngredientCategoryRepository ingredientCategoryRepository;

    public IngredientCategoryService(IngredientCategoryRepository ingredientCategoryRepository) {
        this.ingredientCategoryRepository = ingredientCategoryRepository;
    }

    public List<IngredientCategory> getAllIngredientCategories() {
        return ingredientCategoryRepository.findAll();
    }

    public IngredientCategory getIngredientCategoryById(Long id) {
        return ingredientCategoryRepository.findById(id).orElse(null);
    }

    public IngredientCategory createIngredientCategory(IngredientCategory category) {
        if (category == null) throw new IllegalArgumentException("IngredientCategory ne sme biti null.");
        if (category.getId() != null) throw new IllegalArgumentException("Id mora biti null pri kreiranju.");
        return ingredientCategoryRepository.save(category);
    }

    public IngredientCategory updateIngredientCategory(Long id, IngredientCategory category) {
        if (category == null) throw new IllegalArgumentException("IngredientCategory ne sme biti null.");
        IngredientCategory existing = ingredientCategoryRepository.findById(id).orElse(null);
        if (existing == null) {
            throw new NoSuchElementException("Trazeni entitet nije pronadjen.");
        }
        existing.setName(category.getName());
        return ingredientCategoryRepository.save(existing);
    }

    public void deleteIngredientCategory(Long id) {
        IngredientCategory category = ingredientCategoryRepository.findById(id).orElse(null);
        if (category == null) {
            throw new NoSuchElementException("Trazeni entitet nije pronadjen.");
        }
        ingredientCategoryRepository.deleteById(id);
    }
}
