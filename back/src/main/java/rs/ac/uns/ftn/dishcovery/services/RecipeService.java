package rs.ac.uns.ftn.dishcovery.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import rs.ac.uns.ftn.dishcovery.dto.RecipeCardPage;
import rs.ac.uns.ftn.dishcovery.dto.RecipeCardResponse;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchPage;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.models.Recipe;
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

    @Transactional(readOnly = true)
    public RecipeCardPage findNewest(int page,int size){
        if (page<0){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"page must not be negative");
        }

        if (size<1 || size>100){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"page size must be between 1 and 100");
        }

        long offset=(long)page*size;

        if (offset>Integer.MAX_VALUE){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Requested page is too large");
        }

        long totalElements=recipeRepository.countRecipes();
        long totalPages=(totalElements+size-1)/size;

        if (offset>=totalElements){
            return new RecipeCardPage(List.of(),totalElements,totalPages,page,size);
        }

        List<RecipeCardResponse>content=recipeRepository.findNewest(page, size).stream().map(this::toCardResponse).toList();

           return new RecipeCardPage(
            content,
            totalElements,
            totalPages,
            page,
            size
    );

    }
    private RecipeCardResponse toCardResponse(Recipe recipe) {
    List<String> tags = new ArrayList<>();

    if (recipe.getDishType() != null) {
        tags.add(recipe.getDishType().getName());
    }

    recipe.getDiets().forEach(diet -> tags.add(diet.getName()));
    recipe.getMealTypes().forEach(meal -> tags.add(meal.getName()));

    int totalIngredients = (int) recipe.getIngredients().stream()
            .map(item -> item.getIngredient().getId())
            .distinct()
            .count();

    return new RecipeCardResponse(
            recipe.getId(),
            recipe.getName(),
            recipe.getPrepTime(),
            recipe.getCoverImage() == null
                    ? null
                    : recipe.getCoverImage().getId(),
            recipe.getRating(),
            0,
            tags.stream().distinct().toList(),
            false,
            totalIngredients,
            null,
            null,
            List.of()
    );
}
    


}
