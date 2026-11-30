package rs.ac.uns.ftn.dishcovery.dto;

import java.util.List;
import java.util.UUID;

import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchResult.MissingIngredient;

public record RecipeCardResponse( UUID id,
        String name,
        Integer prepTime,
        UUID coverImageId,
        Double rating,
        long likesCount,
        List<String> tags,
        boolean ingredientsChecked,
        Integer totalIngredientCount,
        Integer availableIngredientCount,
        Boolean canPrepare,
        List<MissingIngredient> missingIngredients){

            public record MissingIngredient(Long id,String name){
                
            }
        }

