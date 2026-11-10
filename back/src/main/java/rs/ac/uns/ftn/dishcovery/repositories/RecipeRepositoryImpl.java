package rs.ac.uns.ftn.dishcovery.repositories;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.models.Ingredient;
import rs.ac.uns.ftn.dishcovery.models.Recipe;

@Repository 
public class RecipeRepositoryImpl implements RecipeRepository {
    
    private final EntityManager entityManager;

    public RecipeRepositoryImpl(EntityManager entityManager){
        this.entityManager=entityManager;
    }

    @Override 
    public List<Recipe> search(RecipeSearchRequest filters, UUID currentUserId){
        
        List<Recipe> result=new ArrayList<Recipe>();
        validate(filters);

        List<Ingredient>availableIds=resolveAvailableIngredients(filters,currentUserId);



        

        return result;

    }

    private void validate(RecipeSearchRequest filters){
        Integer min=filters.getMinPrepTime();
        Integer max=filters.getMaxPrepTime();
        
        if ((min!=null && min<0)|| (max!=null && max<0)){
            throw new IllegalArgumentException("preptime can't be negative");
        }

        if (min!=null && max!=null && min>max){
            throw new IllegalArgumentException("minimim PrepTime can't be greater then maximum PrepTime");
        }

        if (filters.getMaxMissingIngredients()!=null&& filters.getMaxMissingIngredients()<0){
            throw new IllegalArgumentException("number ov missing ingredients can't be negative");
        }


    }

    private List<Ingredient>resolveAvailableIngredients(RecipeSearchRequest filters, UUID currentUserId){
        if (currentUserId==null){
            throw new IllegalArgumentException("you need to sign up first");

        }

        List<Ingredient>userIngredients=entityManager.createQuery("""
                SELECT DISTINCT p.ingredient
                FROM Pantry p
                WHERE p.user.id= userId
                AND p.quantity>0
                """,Ingredient.class).setParameter("userId", currentUserId).getResultList();

                return userIngredients;
    }
    
}
