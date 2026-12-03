package rs.ac.uns.ftn.dishcovery.repositories;

import java.util.List;
import rs.ac.uns.ftn.dishcovery.models.Ingredient;

public interface IngredientRepository {
    public List<Ingredient> getAllIngredients();
    public List<Ingredient> findByName(String name);

    public List<Ingredient> searchByName(String name, int limit);
}
