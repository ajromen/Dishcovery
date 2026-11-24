package rs.ac.uns.ftn.dishcovery.services;

import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchPage;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.repositories.RecipeRepository;

@Service
public class RecipeService {
    
    private final RecipeRepository recipeRepository;

    public RecipeService(RecipeRepository recipeRepository){
        this.recipeRepository=recipeRepository;
    }

    public RecipeSearchPage search(RecipeSearchRequest filters, UUID currentUserId ){
        return recipeRepository.search(filters, currentUserId);
    }

    public RecipeSearchPage searchBySelectedIngredients(Set<Long>ingredientsId,int maxMissing,int page, int size){
        return recipeRepository.searchBySelectedIngredients(ingredientsId, maxMissing, page, size);
    }

    public RecipeSearchPage searchByOwnIngredients(UUID currentUserId,int maxMissing,int page, int size){
        return recipeRepository.searchByOwnIngredients(currentUserId, maxMissing, page, size);
    }
    


}
