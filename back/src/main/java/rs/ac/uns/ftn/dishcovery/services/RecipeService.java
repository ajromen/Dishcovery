package rs.ac.uns.ftn.dishcovery.services;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import rs.ac.uns.ftn.dishcovery.dto.RecipeCardPage;
import rs.ac.uns.ftn.dishcovery.dto.RecipeCardResponse;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchPage;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.models.Ingredient;
import rs.ac.uns.ftn.dishcovery.models.Recipe;
import rs.ac.uns.ftn.dishcovery.models.RecipeIngredient;
import rs.ac.uns.ftn.dishcovery.repositories.PantryRepository;
import rs.ac.uns.ftn.dishcovery.repositories.RecipeRepository;

@Service
public class RecipeService {
    private final RecipeRepository recipeRepository;
    private final PantryRepository pantryRepository;

    public RecipeService(RecipeRepository recipeRepository, PantryRepository pantryRepository){
        this.recipeRepository=recipeRepository;
        this.pantryRepository=pantryRepository;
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
    public RecipeCardPage findNewest(int page,int size, UUID userId){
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

        List<Long>availableIngredientIds=pantryRepository.findAvailableIngredientsIds(userId);
            

            List<Recipe> recipes = recipeRepository.findNewest(page, size);

            List<UUID> recipeIds = recipes.stream()
                    .map(Recipe::getId)
                    .toList();

            Map<UUID, Long> likesCounts =
                    recipeRepository.findLikesCount(recipeIds);

            List<RecipeCardResponse> content = recipes.stream()
                    .map(recipe -> toCardResponse(
                            recipe,
                            likesCounts.getOrDefault(recipe.getId(), 0L),
                            availableIngredientIds
                    ))
        .toList();
           return new RecipeCardPage(
            content,
            totalElements,
            totalPages,
            page,
            size
    );

    }
    private RecipeCardResponse toCardResponse(Recipe recipe, long likesCount, List<Long> availableIngredientsIds) {
    List<String> tags = new ArrayList<>();

    if (recipe.getDishType() != null) {
        tags.add(recipe.getDishType().getName());
    }

    recipe.getDiets().forEach(diet -> tags.add(diet.getName()));
    recipe.getMealTypes().forEach(meal -> tags.add(meal.getName()));

    Set<Long> checkedIngredientIds=new HashSet<>();
    List<RecipeCardResponse.MissingIngredient>missingIngredients=new ArrayList<>();

    for (RecipeIngredient item: recipe.getIngredients()){
        Ingredient ingredient=item.getIngredient();

        if (checkedIngredientIds.add(ingredient.getId())){
            if (!availableIngredientsIds.contains(ingredient.getId())){
                missingIngredients.add(new RecipeCardResponse.MissingIngredient(
                    ingredient.getId(),ingredient.getName()
                ));
            }
        }
    }

    int totalIngredients=checkedIngredientIds.size();
    int availableIngredients=totalIngredients-missingIngredients.size();

    boolean canPrepare=missingIngredients.isEmpty();


    return new RecipeCardResponse(
            recipe.getId(),
            recipe.getName(),
            recipe.getPrepTime(),
            recipe.getCoverImage() == null
                    ? null
                    : recipe.getCoverImage().getId(),
            recipe.getRating(),
            likesCount,
            tags.stream().distinct().toList(),
            true,
            totalIngredients,
            availableIngredients,
            canPrepare,
            missingIngredients
    );
}

@Transactional (readOnly = true)
public RecipeCardPage findMostPopular(int page, int size,UUID userId){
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
    List<Long>availableIngredientIds=pantryRepository.findAvailableIngredientsIds(userId);

    List<Recipe> recipes=recipeRepository.findMostPopular(page, size);

    List<UUID>recipeIds=recipes.stream().map(Recipe::getId).toList();

     Map<UUID, Long> likesCounts =
                    recipeRepository.findLikesCount(recipeIds);

            List<RecipeCardResponse> content = recipes.stream()
                    .map(recipe -> toCardResponse(
                            recipe,
                            likesCounts.getOrDefault(recipe.getId(), 0L),
                            availableIngredientIds
                    ))
        .toList();
           return new RecipeCardPage(
            content,
            totalElements,
            totalPages,
            page,
            size
    );


}

@Transactional (readOnly = true)
public RecipeCardPage findReadyToCook  (int page, int size,UUID userId){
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

        long totalElements=recipeRepository.countReadyToCook(userId);
        long totalPages=(totalElements+size-1)/size;

        if (offset>=totalElements){
            return new RecipeCardPage(List.of(),totalElements,totalPages,page,size);
        }

        List<Long>availableIngredientIds=pantryRepository.findAvailableIngredientsIds(userId);
            

            List<Recipe> recipes = recipeRepository.findReadyToCook(userId,page, size);

            List<UUID> recipeIds = recipes.stream()
                    .map(Recipe::getId)
                    .toList();

            Map<UUID, Long> likesCounts =
                    recipeRepository.findLikesCount(recipeIds);

            List<RecipeCardResponse> content = recipes.stream()
                    .map(recipe -> toCardResponse(
                            recipe,
                            likesCounts.getOrDefault(recipe.getId(), 0L),
                            availableIngredientIds
                    ))
        .toList();
           return new RecipeCardPage(
            content,
            totalElements,
            totalPages,
            page,
            size
    );
}  


}
