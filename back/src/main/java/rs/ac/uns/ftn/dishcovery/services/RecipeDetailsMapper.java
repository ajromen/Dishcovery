package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.stereotype.Component;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeDetailsResponse;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeDetailsResponse.*;
import rs.ac.uns.ftn.dishcovery.models.*;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Component
public class RecipeDetailsMapper {

    private static final String IMAGE_URL = "/api/images/";

    private static final Set<String> NON_COOKING = Set.of(
            "no thermal processing", "without thermal processing", "other"
    );

    private final RecipeCardMapper cardMapper;

    public RecipeDetailsMapper(RecipeCardMapper cardMapper) {
        this.cardMapper = cardMapper;
    }

    private static boolean isCooking(PreparationStep s) {
        return s.getPreparationType() != null
                && !NON_COOKING.contains(s.getPreparationType().getName().trim().toLowerCase(Locale.ROOT));
    }

    public RecipeDetailsResponse toDetails(Recipe r, boolean liked) {
        return toDetails(r, liked, null);
    }

    public RecipeDetailsResponse toDetails(Recipe r, boolean liked, Set<Long> pantryIngredientIds) {
        int cooking = r.getSteps().stream()
                .filter(s -> s.getDuration() != null && isCooking(s))
                .mapToInt(PreparationStep::getDuration)
                .sum();

        int prepFromSteps = r.getSteps().stream()
                .filter(s -> s.getDuration() != null && !isCooking(s))
                .mapToInt(PreparationStep::getDuration)
                .sum();

        // No step durations at all (e.g. seed recipes without steps): fall back to the stored total.
        boolean hasStepTimes = cooking > 0 || prepFromSteps > 0;
        Integer prep = hasStepTimes ? (Integer) prepFromSteps : r.getPrepTime();

        Recipe orig = r.getOriginalRecipe();

        return new RecipeDetailsResponse(
                r.getId(),
                r.getName(),
                r.getDescription(),
                IMAGE_URL + r.getCoverImage().getId(),
                r.getPhotos().stream().map(i -> IMAGE_URL + i.getId()).toList(),
                r.getPrepVideo(),
                prep != null && prep > 0 ? prep : null,
                cooking > 0 ? cooking : null,
                r.getPortions(),
                r.getRating(),
                r.getRateCount(),
                r.getFavoriteCount() != null ? r.getFavoriteCount() : 0,
                liked,
                r.getCreatedAt(),
                cardMapper.toAuthor(r.getAuthor()),
                cardMapper.toLocation(r.getLocation()),
                new NamedRef(String.valueOf(r.getDishType().getId()), r.getDishType().getName()),
                cardMapper.toTags(r),
                orig != null,
                orig != null ? new OriginalRef(orig.getId(), orig.getName()) : null,
                r.getModifyDescription(),
                r.getIngredients().stream().map(line -> toLine(line, pantryIngredientIds)).toList(),
                r.getSteps().stream().map(this::toStep).toList()
        );
    }


    private IngredientLine toLine(RecipeIngredient ri, Set<Long> pantryIngredientIds) {
        Ingredient i = ri.getIngredient();
        Boolean inPantry = pantryIngredientIds == null ? null : pantryIngredientIds.contains(i.getId());
        return new IngredientLine(
                ri.getId(),
                i.getName(),
                i.getBrand(),
                ri.getQuantity(),
                ri.getUnit() != null ? ri.getUnit().getAbbreviation() : null,
                inPantry);
    }

    private StepResponse toStep(PreparationStep s) {
        List<String> photos = s.getPhotos().stream()
                .map(i -> IMAGE_URL + i.getId()).toList();
        return new StepResponse(
                s.getStepNumber(),
                s.getTitle(),
                s.getDescription(),
                s.getPreparationType().getName(),
                s.getDuration(),
                photos
        );
    }
}