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
        if (id == null) throw new IllegalArgumentException("Id can't be null.");
        return ingredientCategoryRepository.findById(id).orElse(null);
    }

    public IngredientCategory createIngredientCategory(IngredientCategory category) {
        if (category == null) throw new IllegalArgumentException("IngredientCategory cannot be null.");
        if (category.getId() != null) throw new IllegalArgumentException("Id must be null when creating.");
        return ingredientCategoryRepository.save(category);
    }

    public IngredientCategory updateIngredientCategory(Long id, IngredientCategory category) {
        if (id == null || category == null) throw new IllegalArgumentException("Parameters can't be null.");
        IngredientCategory existing = ingredientCategoryRepository.findById(id).orElse(null);
        if (existing == null) {
            throw new NoSuchElementException("Requested entity was not found.");
        }
        existing.setName(category.getName());
        return ingredientCategoryRepository.save(existing);
    }

    public void deleteIngredientCategory(Long id) {
        if (id == null) throw new IllegalArgumentException("Id can't be null.");
        IngredientCategory category = ingredientCategoryRepository.findById(id).orElse(null);
        if (category == null) {
            throw new NoSuchElementException("Requested entity was not found.");
        }
        ingredientCategoryRepository.deleteById(id);
    }
}
