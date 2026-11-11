package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.dishcovery.models.IngredientCategory;
import rs.ac.uns.ftn.dishcovery.repositories.IngredientCategoryRepository;

import java.util.List;
import java.util.Optional;

@Service
public class IngredientCategoryService {

    private final IngredientCategoryRepository ingredientCategoryRepository;

    public IngredientCategoryService(IngredientCategoryRepository ingredientCategoryRepository) {
        this.ingredientCategoryRepository = ingredientCategoryRepository;
    }

    public List<IngredientCategory> getAllIngredientCategories() {
        return ingredientCategoryRepository.findAll();
    }

    public Optional<IngredientCategory> getIngredientCategoryById(Long id) {
        return ingredientCategoryRepository.findById(id);
    }

    public IngredientCategory createIngredientCategory(IngredientCategory category) {
        return ingredientCategoryRepository.save(category);
    }

    public Optional<IngredientCategory> updateIngredientCategory(Long id, IngredientCategory category) {
        return ingredientCategoryRepository.findById(id).map(existingCategory -> {
            existingCategory.setName(category.getName());
            return ingredientCategoryRepository.save(existingCategory);
        });
    }

    public void deleteIngredientCategory(Long id) {
        ingredientCategoryRepository.deleteById(id);
    }
}
