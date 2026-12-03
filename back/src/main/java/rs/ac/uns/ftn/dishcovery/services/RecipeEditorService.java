package rs.ac.uns.ftn.dishcovery.services;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeDetailsResponse;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeUpsertRequest;
import rs.ac.uns.ftn.dishcovery.models.Diet;
import rs.ac.uns.ftn.dishcovery.models.DishType;
import rs.ac.uns.ftn.dishcovery.models.Image;
import rs.ac.uns.ftn.dishcovery.models.Ingredient;
import rs.ac.uns.ftn.dishcovery.models.MealType;
import rs.ac.uns.ftn.dishcovery.models.MeasuringUnit;
import rs.ac.uns.ftn.dishcovery.models.PreparationStep;
import rs.ac.uns.ftn.dishcovery.models.PreparationType;
import rs.ac.uns.ftn.dishcovery.models.Recipe;
import rs.ac.uns.ftn.dishcovery.models.RecipeIngredient;
import rs.ac.uns.ftn.dishcovery.models.User;
import rs.ac.uns.ftn.dishcovery.repositories.DietRepository;
import rs.ac.uns.ftn.dishcovery.repositories.DishTypeRepository;
import rs.ac.uns.ftn.dishcovery.repositories.ImageRepository;
import rs.ac.uns.ftn.dishcovery.repositories.MealTypeRepository;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RecipeEditorService {

    private static final int MAX_IMAGES = 10;
    private static final int MAX_STEP_PHOTOS = 5;

    private final EntityManager em;
    private final DishTypeRepository dishTypeRepository;
    private final MealTypeRepository mealTypeRepository;
    private final DietRepository dietRepository;
    private final ImageRepository imageRepository;
    private final LocationService locationService;
    private final RecipeDetailsMapper detailsMapper;

    public RecipeDetailsResponse create(RecipeUpsertRequest request, UUID authorId) {
        validateImages(request);

        User author = em.find(User.class, authorId);
        if (author == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }

        Recipe recipe = new Recipe();
        applyDetails(recipe, request);
        recipe.setAuthor(author);
        recipe.setRating(0.0);
        recipe.setRateCount(0);
        recipe.setFavoriteCount(0);

        List<Image> images = loadImages(request.imageIds());
        recipe.setCoverImage(findCover(images, request.coverImageId()));
        recipe.setPhotos(photosFrom(images, request.coverImageId()));

        addIngredients(recipe, request.ingredients());
        addSteps(recipe, request.steps());

        em.persist(recipe);
        author.setNumberOfRecipes((author.getNumberOfRecipes() == null ? 0 : author.getNumberOfRecipes()) + 1);

        em.flush();
        return detailsMapper.toDetails(recipe, false);
    }

    public RecipeDetailsResponse update(UUID recipeId, RecipeUpsertRequest request, UUID currentUserId) {
        Recipe recipe = em.find(Recipe.class, recipeId);
        if (recipe == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found");
        }

        if (!recipe.getAuthor().getId().equals(currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only edit your own recipes");
        }

        if (recipeId.equals(request.originalRecipeId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A recipe cannot be a remix of itself");
        }

        validateImages(request);
        applyDetails(recipe, request);

        recipe.getIngredients().clear();
        addIngredients(recipe, request.ingredients());

        recipe.getSteps().clear();
        em.flush();
        addSteps(recipe, request.steps());

        em.flush();
        replaceImages(recipeId, request.imageIds(), request.coverImageId());
        em.clear();

        Recipe updated = em.find(Recipe.class, recipeId);
        return detailsMapper.toDetails(updated, false);
    }

    private void applyDetails(Recipe recipe, RecipeUpsertRequest request) {
        recipe.setName(request.name().trim());
        recipe.setDescription(trimToNull(request.description()));
        recipe.setPortions(request.portions());
        recipe.setPrepTime(request.prepTime());
        recipe.setPrepVideo(trimToNull(request.prepVideo()));

        DishType dishType = dishTypeRepository.findById(request.dishTypeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dish type not found"));
        recipe.setDishType(dishType);
        recipe.setMealTypes(resolveMealTypes(request.mealTypeIds()));
        recipe.setDiets(resolveDiets(request.dietIds()));

        recipe.setLocation(resolveLocation(request.country(), request.region(), request.city()));
        recipe.setOriginalRecipe(resolveOriginalRecipe(request.originalRecipeId()));

        boolean isRemix = recipe.getOriginalRecipe() != null;
        recipe.setModifyDescription(isRemix ? trimToNull(request.modifyDescription()) : null);
    }

    private Set<MealType> resolveMealTypes(List<Long> ids) {
        Set<Long> wanted = distinctIds(ids);
        if (wanted.isEmpty()) return new LinkedHashSet<>();

        List<MealType> found = mealTypeRepository.findAllById(wanted);
        if (found.size() != wanted.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more meal types were not found");
        }
        return new LinkedHashSet<>(found);
    }

    private Set<Diet> resolveDiets(List<Long> ids) {
        Set<Long> wanted = distinctIds(ids);
        if (wanted.isEmpty()) return new LinkedHashSet<>();

        List<Diet> found = dietRepository.findAllById(wanted);
        if (found.size() != wanted.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more diets were not found");
        }
        return new LinkedHashSet<>(found);
    }

    private Set<Long> distinctIds(List<Long> ids) {
        return ids == null ? Set.of() : new LinkedHashSet<>(ids);
    }

    private rs.ac.uns.ftn.dishcovery.models.Location resolveLocation(String country, String region, String city) {
        if (isBlank(country)) {
            if (!isBlank(region) || !isBlank(city)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Country is required when a region or city is set");
            }
            return null;
        }
        return locationService.resolveOrCreate(country, region, city);
    }

    private Recipe resolveOriginalRecipe(UUID originalRecipeId) {
        if (originalRecipeId == null) return null;
        Recipe original = em.find(Recipe.class, originalRecipeId);
        if (original == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Original recipe not found");
        }
        return original;
    }

    private void addIngredients(Recipe recipe, List<RecipeUpsertRequest.RecipeIngredientRequest> requested) {
        if (requested == null) return;

        for (RecipeUpsertRequest.RecipeIngredientRequest request : requested) {
            if (request == null || isBlank(request.name())) continue;

            MeasuringUnit unit = null;
            if (request.unitId() != null) {
                unit = em.find(MeasuringUnit.class, request.unitId());
                if (unit == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Measuring unit not found");
                }
            }

            RecipeIngredient ingredient = new RecipeIngredient();
            ingredient.setRecipe(recipe);
            ingredient.setIngredient(resolveIngredient(request.name(), request.brand()));
            ingredient.setQuantity(request.quantity());
            ingredient.setUnit(unit);
            recipe.getIngredients().add(ingredient);
        }
    }

    private void addSteps(Recipe recipe, List<RecipeUpsertRequest.RecipeStepRequest> requested) {
        if (requested == null || requested.isEmpty()) return;

        int stepNumber = 1;
        for (RecipeUpsertRequest.RecipeStepRequest request : requested) {
            if (request == null) continue;

            PreparationType type = em.find(PreparationType.class, request.preparationTypeId());
            if (type == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preparation type not found");
            }

            if (type.isTimeRequired() && request.duration() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Duration is required for preparation type: " + type.getName());
            }

            List<UUID> photoIds = request.photoIds() == null ? List.of() : request.photoIds();
            Set<UUID> uniquePhotoIds = new LinkedHashSet<>(photoIds);
            if (uniquePhotoIds.size() != photoIds.size()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Duplicate step photo ids are not allowed");
            }
            if (photoIds.size() > MAX_STEP_PHOTOS) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "A preparation step can have at most " + MAX_STEP_PHOTOS + " photos");
            }

            PreparationStep step = new PreparationStep();
            step.setRecipe(recipe);
            step.setStepNumber(stepNumber++);
            step.setTitle(request.title().trim());
            step.setDescription(trimToNull(request.description()));
            step.setPreparationType(type);
            step.setDuration(request.duration());
            step.setPhotos(loadImages(photoIds));

            recipe.getSteps().add(step);
        }
    }

    private Ingredient resolveIngredient(String rawName, String rawBrand) {
        String name = rawName.trim();
        String brand = trimToNull(rawBrand);

        List<Ingredient> matches = em.createQuery("""
                        SELECT i FROM Ingredient i
                        WHERE LOWER(i.name) = LOWER(:name)
                        ORDER BY i.id
                        """, Ingredient.class)
                .setParameter("name", name)
                .getResultList();

        for (Ingredient match : matches) {
            if (brand == null ? match.getBrand() == null : brand.equalsIgnoreCase(match.getBrand())) {
                return match;
            }
        }

        Ingredient ingredient = new Ingredient();
        ingredient.setName(name);
        ingredient.setBrand(brand);
        em.persist(ingredient);
        return ingredient;
    }

    private void validateImages(RecipeUpsertRequest request) {
        List<UUID> imageIds = request.imageIds();
        if (imageIds == null || imageIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one image is required");
        }

        Set<UUID> unique = new LinkedHashSet<>(imageIds);
        if (unique.size() != imageIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duplicate image ids are not allowed");
        }
        if (unique.size() > MAX_IMAGES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A recipe can have at most 10 images");
        }
        if (request.coverImageId() == null || !unique.contains(request.coverImageId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cover image must be one of the recipe images");
        }
    }

    private List<Image> loadImages(List<UUID> imageIds) {
        List<Image> images = imageRepository.findAllById(imageIds);
        if (images.size() != imageIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more images were not found");
        }
        return images;
    }

    private Image findCover(List<Image> images, UUID coverImageId) {
        return images.stream()
                .filter(image -> image.getId().equals(coverImageId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cover image not found"));
    }

    private List<Image> photosFrom(List<Image> images, UUID coverImageId) {
        List<Image> photos = new ArrayList<>();
        for (Image image : images) {
            if (!image.getId().equals(coverImageId)) photos.add(image);
        }
        return photos;
    }

    private void replaceImages(UUID recipeId, List<UUID> imageIds, UUID coverImageId) {
        loadImages(imageIds);

        em.createNativeQuery("""
                        DELETE FROM recipe_image
                        WHERE recipe_id = CAST(:recipeId AS uuid)
                        """)
                .setParameter("recipeId", recipeId)
                .executeUpdate();

        for (UUID imageId : imageIds) {
            if (imageId.equals(coverImageId)) continue;

            em.createNativeQuery("""
                            INSERT INTO recipe_image (recipe_id, image_id)
                            VALUES (CAST(:recipeId AS uuid), CAST(:imageId AS uuid))
                            """)
                    .setParameter("recipeId", recipeId)
                    .setParameter("imageId", imageId)
                    .executeUpdate();
        }

        em.createNativeQuery("""
                        UPDATE recipe
                        SET cover_image_id = CAST(:coverImageId AS uuid)
                        WHERE id = CAST(:recipeId AS uuid)
                        """)
                .setParameter("coverImageId", coverImageId)
                .setParameter("recipeId", recipeId)
                .executeUpdate();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
