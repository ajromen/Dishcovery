package rs.ac.uns.ftn.dishcovery.services;

import rs.ac.uns.ftn.dishcovery.repositories.IngredientRepository;
import java.util.List;

import org.springframework.stereotype.Service;

import rs.ac.uns.ftn.dishcovery.models.Ingredient;

@Service 
public class IngredientService {
    private final IngredientRepository ingredientRepository;

    public IngredientService(IngredientRepository ingredientRepository){
        this.ingredientRepository=ingredientRepository;
    }

    public List<Ingredient>getAllIngredients(){
        return ingredientRepository.getAllIngredients();
    }

    public List<Ingredient>findByName(String name){
        return ingredientRepository.findByName(name);
    }

    public List<Ingredient> searchByName(String name, int limit) {
        return ingredientRepository.searchByName(name, limit);
    }
}
