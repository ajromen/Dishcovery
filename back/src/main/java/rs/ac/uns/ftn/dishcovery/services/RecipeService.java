package rs.ac.uns.ftn.dishcovery.services;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.dishcovery.dto.recipe.LikeResponse;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeCardPage;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeCardResponse;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeSearchPage;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeSearchResult;
import rs.ac.uns.ftn.dishcovery.models.Recipe;
import rs.ac.uns.ftn.dishcovery.models.User;
import rs.ac.uns.ftn.dishcovery.repositories.PantryRepository;
import rs.ac.uns.ftn.dishcovery.repositories.RecipeRepository;

@Service
public class RecipeService {
    private final RecipeRepository recipeRepository;
    private final PantryRepository pantryRepository;
    private final RecipeCardMapper cardMapper;
    private final EntityManager em;
    private final ReportContentService reportContent;

    public RecipeService(RecipeRepository recipeRepository, PantryRepository pantryRepository,
                         RecipeCardMapper cardMapper, EntityManager em, ReportContentService reportContent) {
        this.recipeRepository = recipeRepository;
        this.pantryRepository = pantryRepository;
        this.cardMapper = cardMapper;
        this.em = em;
        this.reportContent = reportContent;
    }

    @Transactional(readOnly = true)
    public RecipeCardPage findByAuthor(UUID authorId, UUID currentUserId, int page, int size) {
        return toCards(recipeRepository.findByAuthor(authorId, page, size), currentUserId);
    }

    @Transactional(readOnly = true)
    public RecipeCardPage search(RecipeSearchRequest filters, UUID currentUserId) {
        return toCards(recipeRepository.search(filters, currentUserId), currentUserId);
    }

    @Transactional(readOnly = true)
    public RecipeCardPage searchBySelectedIngredients(Set<Long> ingredientsId, int maxMissing, int page, int size,
                                                      UUID currentUserId) {
        return toCards(recipeRepository.searchBySelectedIngredients(ingredientsId, maxMissing, page, size),
                currentUserId);
    }

    @Transactional(readOnly = true)
    public RecipeCardPage searchByOwnIngredients(UUID currentUserId, int maxMissing, int page, int size) {
        return toCards(recipeRepository.searchByOwnIngredients(currentUserId, maxMissing, page, size),
                currentUserId);
    }

    private RecipeCardPage toCards(RecipeSearchPage page, UUID currentUserId) {
        List<UUID> ids = page.content().stream().map(RecipeSearchResult::id).toList();

        Map<UUID, Recipe> recipes = ids.isEmpty() ? Map.of()
                : em.createQuery("SELECT r FROM Recipe r WHERE r.id IN :ids", Recipe.class)
                .setParameter("ids", ids)
                .getResultList().stream()
                .collect(Collectors.toMap(Recipe::getId, Function.identity()));

        Set<UUID> liked = likedAmong(currentUserId, ids);

        List<RecipeCardResponse> cards = page.content().stream().map(result -> {
            // pantry block only when the search actually checked ingredients
            Set<Long> missing = result.ingredientsChecked()
                    ? result.missingIngredients().stream()
                    .map(RecipeSearchResult.MissingIngredient::id).collect(Collectors.toSet())
                    : null;
            return cardMapper.toCard(recipes.get(result.id()), liked.contains(result.id()), missing);
        }).toList();

        return new RecipeCardPage(cards, page.totalElements(), page.totalPages(), page.page(), page.size());
    }

    private Set<UUID> likedAmong(UUID userId, Collection<UUID> recipeIds) {
        if (userId == null || recipeIds.isEmpty()) return Set.of();
        return new HashSet<>(em.createQuery(
                        "SELECT l FROM User u JOIN u.likedRecipes l WHERE u.id = :uid AND l IN :ids", UUID.class)
                .setParameter("uid", userId)
                .setParameter("ids", recipeIds)
                .getResultList());
    }

    @Transactional(readOnly = true)
    public RecipeCardPage findNewest(int page, int size, UUID userId) {
        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must not be negative");
        }
        if (size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page size must be between 1 and 100");
        }

        long offset = (long) page * size;
        if (offset > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Requested page is too large");
        }

        long totalElements = recipeRepository.countRecipes();
        long totalPages = (totalElements + size - 1) / size;
        if (offset >= totalElements) {
            return new RecipeCardPage(List.of(), totalElements, totalPages, page, size);
        }

        List<Recipe> recipes = recipeRepository.findNewest(page, size);
        List<RecipeCardResponse> content = toHomepageCards(recipes, userId);
        return new RecipeCardPage(content, totalElements, totalPages, page, size);
    }

    @Transactional(readOnly = true)
    public RecipeCardPage findMostPopular(int page, int size, UUID userId) {
        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must not be negative");
        }
        if (size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page size must be between 1 and 100");
        }

        long offset = (long) page * size;
        if (offset > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Requested page is too large");
        }

        long totalElements = recipeRepository.countRecipes();
        long totalPages = (totalElements + size - 1) / size;
        if (offset >= totalElements) {
            return new RecipeCardPage(List.of(), totalElements, totalPages, page, size);
        }

        List<Recipe> recipes = recipeRepository.findMostPopular(page, size);
        List<RecipeCardResponse> content = toHomepageCards(recipes, userId);
        return new RecipeCardPage(content, totalElements, totalPages, page, size);
    }

    @Transactional(readOnly = true)
    public RecipeCardPage findReadyToCook(int page, int size, UUID userId) {
        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must not be negative");
        }
        if (size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page size must be between 1 and 100");
        }

        long offset = (long) page * size;
        if (offset > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Requested page is too large");
        }

        long totalElements = recipeRepository.countReadyToCook(userId);
        long totalPages = (totalElements + size - 1) / size;
        if (offset >= totalElements) {
            return new RecipeCardPage(List.of(), totalElements, totalPages, page, size);
        }

        List<Recipe> recipes = recipeRepository.findReadyToCook(userId, page, size);
        List<RecipeCardResponse> content = toHomepageCards(recipes, userId);
        return new RecipeCardPage(content, totalElements, totalPages, page, size);
    }

    private List<RecipeCardResponse> toHomepageCards(List<Recipe> recipes, UUID userId) {
        Set<Long> availableIngredientIds = new HashSet<>(
                pantryRepository.findAvailableIngredientsIds(userId));
        List<UUID> recipeIds = recipes.stream().map(Recipe::getId).toList();
        Set<UUID> liked = likedAmong(userId, recipeIds);

        return recipes.stream().map(recipe -> {
            Set<Long> missingIngredientIds = recipe.getIngredients().stream()
                    .map(item -> item.getIngredient().getId())
                    .filter(id -> !availableIngredientIds.contains(id))
                    .collect(Collectors.toSet());
            return cardMapper.toCard(recipe, liked.contains(recipe.getId()), missingIngredientIds);
        }).toList();
    }

    @Transactional
    public LikeResponse setLiked(UUID userId, UUID recipeId, boolean liked) {
        boolean exists = em.createQuery("SELECT COUNT(r) > 0 FROM Recipe r WHERE r.id = :id", Boolean.class)
                .setParameter("id", recipeId)
                .getSingleResult();
        if (!exists)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found");

        int changed = liked
                ? em.createNativeQuery("""
                        INSERT INTO user_liked_recipe (user_id, recipe_id)
                        SELECT CAST(:u AS uuid), CAST(:r AS uuid)
                        WHERE NOT EXISTS (SELECT 1 FROM user_liked_recipe
                                          WHERE user_id = CAST(:u AS uuid) AND recipe_id = CAST(:r AS uuid))
                        """)
                .setParameter("u", userId).setParameter("r", recipeId).executeUpdate()
                : em.createNativeQuery("""
                        DELETE FROM user_liked_recipe
                        WHERE user_id = CAST(:u AS uuid) AND recipe_id = CAST(:r AS uuid)
                        """)
                .setParameter("u", userId).setParameter("r", recipeId).executeUpdate();

        if (changed > 0) {
            em.createQuery(liked
                            ? "UPDATE Recipe r SET r.favoriteCount = COALESCE(r.favoriteCount, 0) + 1 WHERE r.id = :id"
                            : "UPDATE Recipe r SET r.favoriteCount = CASE WHEN COALESCE(r.favoriteCount, 0) > 0 "
                            + "THEN r.favoriteCount - 1 ELSE 0 END WHERE r.id = :id")
                    .setParameter("id", recipeId)
                    .executeUpdate();
        }

        Integer count = em.createQuery("SELECT COALESCE(r.favoriteCount, 0) FROM Recipe r WHERE r.id = :id", Integer.class)
                .setParameter("id", recipeId)
                .getSingleResult();

        return new LikeResponse(userId, recipeId, liked, count);
    }


    @Transactional(readOnly = true)
    public RecipeCardPage findLikedByUser(UUID userId, int page, int size) {
        List<UUID> likedIds = em.createQuery(
                        "SELECT l FROM User u JOIN u.likedRecipes l WHERE u.id = :uid",
                        UUID.class)
                .setParameter("uid", userId)
                .getResultList();

        int totalElements = likedIds.size();
        int fromIndex = Math.min(page * size, totalElements);
        int toIndex = Math.min(fromIndex + size, totalElements);

        List<UUID> pageIds = likedIds.subList(fromIndex, toIndex);

        Map<UUID, Recipe> recipes = pageIds.isEmpty() ? Map.of()
                : em.createQuery("SELECT r FROM Recipe r WHERE r.id IN :ids", Recipe.class)
                .setParameter("ids", pageIds)
                .getResultList().stream()
                .collect(Collectors.toMap(Recipe::getId, Function.identity()));

        Set<UUID> liked = new HashSet<>(pageIds);

        List<RecipeCardResponse> cards = pageIds.stream()
                .filter(recipes::containsKey)
                .map(id -> cardMapper.toCard(recipes.get(id), liked.contains(id), null))
                .toList();

        int totalPages = (int) Math.ceil((double) totalElements / size);

        return new RecipeCardPage(cards, totalElements, totalPages, page, size);
    }

    @Transactional(readOnly = true)
    public RecipeCardPage findRecentlyViewedByUser(UUID userId, int page, int size) {
        User user = em.find(User.class, userId);

        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }

        List<UUID> viewedIds = user.getRecentlyViewed() == null
                ? List.of()
                : user.getRecentlyViewed();

        int totalElements = viewedIds.size();
        int fromIndex = Math.min(page * size, totalElements);
        int toIndex = Math.min(fromIndex + size, totalElements);

        List<UUID> pageIds = viewedIds.subList(fromIndex, toIndex);

        Map<UUID, Recipe> recipes = pageIds.isEmpty() ? Map.of()
                : em.createQuery("SELECT r FROM Recipe r WHERE r.id IN :ids", Recipe.class)
                .setParameter("ids", pageIds)
                .getResultList().stream()
                .collect(Collectors.toMap(Recipe::getId, Function.identity()));

        List<RecipeCardResponse> cards = pageIds.stream()
                .filter(recipes::containsKey)
                .map(id -> cardMapper.toCard(recipes.get(id), false, null))
                .toList();

        int totalPages = (int) Math.ceil((double) totalElements / size);

        return new RecipeCardPage(cards, totalElements, totalPages, page, size);
    }

    @Transactional
    public void addRecentlyViewed(UUID userId, UUID recipeId) {
        User user = em.find(User.class, userId);

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found"
            );
        }

        boolean exists = em.createQuery(
                        "SELECT COUNT(r) > 0 FROM Recipe r WHERE r.id = :id",
                        Boolean.class
                )
                .setParameter("id", recipeId)
                .getSingleResult();

        if (!exists) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Recipe not found"
            );
        }

        List<UUID> recentlyViewed = user.getRecentlyViewed();

        recentlyViewed.remove(recipeId);
        recentlyViewed.add(0, recipeId);

        if (recentlyViewed.size() > 50) {
            recentlyViewed.subList(50, recentlyViewed.size()).clear();
        }

        user.setRecentlyViewed(recentlyViewed);
    }

    @Transactional
    public void deleteRecipe(UUID recipeId, UUID currentUserId) {
        Recipe recipe = em.find(Recipe.class, recipeId);
        if (recipe == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found");
        }

        if (!recipe.getAuthor().getId().equals(currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own recipes");
        }

        preserveReportsForRecipe(recipeId);
        deleteReviewCommentsForRecipe(recipeId);

        em.createNativeQuery("""
                        DELETE FROM user_liked_recipe
                        WHERE recipe_id = CAST(:id AS uuid)
                        """)
                .setParameter("id", recipeId)
                .executeUpdate();

        em.createNativeQuery("""
                        UPDATE users
                        SET recently_viewed = array_remove(recently_viewed, CAST(:id AS uuid))
                        WHERE recently_viewed IS NOT NULL
                          AND CAST(:id AS uuid) = ANY(recently_viewed)
                        """)
                .setParameter("id", recipeId)
                .executeUpdate();

        em.createNativeQuery("""
                        UPDATE recipe
                        SET original_recipe_id = NULL
                        WHERE original_recipe_id = CAST(:id AS uuid)
                        """)
                .setParameter("id", recipeId)
                .executeUpdate();

        User author = recipe.getAuthor();
        int recipeCount = author.getNumberOfRecipes() == null ? 0 : author.getNumberOfRecipes();
        author.setNumberOfRecipes(Math.max(0, recipeCount - 1));

        em.remove(recipe);
    }

    private void preserveReportsForRecipe(UUID recipeId) {
        reportContent.beforeRecipeDeletion(recipeId);
        Recipe recipe = em.find(Recipe.class, recipeId);
        if (recipe.getCoverImage() != null) reportContent.beforeImageDeletion(recipe.getCoverImage().getId());
        recipe.getPhotos().forEach(image -> reportContent.beforeImageDeletion(image.getId()));
        recipe.getSteps().forEach(step -> step.getPhotos().forEach(image -> reportContent.beforeImageDeletion(image.getId())));
    }

    @SuppressWarnings("unchecked")
    private void deleteReviewCommentsForRecipe(UUID recipeId) {
        List<UUID> commentImageIds = em.createNativeQuery("""
                        SELECT image_id FROM review_comment_image
                        WHERE review_comment_id IN (
                            SELECT id FROM review_comment WHERE recipe_id = CAST(:id AS uuid)
                        )
                        """)
                .setParameter("id", recipeId)
                .getResultList();

        commentImageIds.forEach(reportContent::beforeImageDeletion);

        em.createNativeQuery("""
                        UPDATE review_comment
                        SET replies_to_id = NULL
                        WHERE replies_to_id IN (
                            SELECT id FROM review_comment WHERE recipe_id = CAST(:id AS uuid)
                        )
                        """)
                .setParameter("id", recipeId)
                .executeUpdate();

        em.createNativeQuery("""
                        DELETE FROM review_comment_image
                        WHERE review_comment_id IN (
                            SELECT id FROM review_comment WHERE recipe_id = CAST(:id AS uuid)
                        )
                        """)
                .setParameter("id", recipeId)
                .executeUpdate();

        em.createNativeQuery("""
                        DELETE FROM review_comment
                        WHERE recipe_id = CAST(:id AS uuid)
                        """)
                .setParameter("id", recipeId)
                .executeUpdate();

        if (!commentImageIds.isEmpty()) {
            for (UUID imageId : commentImageIds) {
                em.createNativeQuery("DELETE FROM image WHERE id = :id")
                        .setParameter("id", imageId)
                        .executeUpdate();
            }
        }
    }
}
