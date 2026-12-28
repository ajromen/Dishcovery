package rs.ac.uns.ftn.dishcovery.services;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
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
import rs.ac.uns.ftn.dishcovery.repositories.UserRepository;
import rs.ac.uns.ftn.dishcovery.repositories.ReviewCommentRepository;
import rs.ac.uns.ftn.dishcovery.repositories.ImageRepository;

/**
 * recipe service, does recipe stuff
 */
@Service
public class RecipeService {
    private final RecipeRepository recipeRepository;
    private final PantryRepository pantryRepository;
    private final RecipeCardMapper cardMapper;
    private final UserRepository userRepository;
    private final ReviewCommentRepository comments;
    private final ImageRepository images;
    private final RecipeSearchService recipeSearchService;
    private final ReportContentService reportContent;

    public RecipeService(RecipeRepository recipeRepository, PantryRepository pantryRepository,
                         RecipeCardMapper cardMapper, UserRepository userRepository, ReportContentService reportContent,
                         ReviewCommentRepository comments, ImageRepository images, RecipeSearchService recipeSearchService) {
        this.recipeRepository = recipeRepository;
        this.pantryRepository = pantryRepository;
        this.cardMapper = cardMapper;
        this.userRepository = userRepository;
        this.comments = comments;
        this.images = images;
        this.recipeSearchService = recipeSearchService;
        this.reportContent = reportContent;
    }

    /**
     * gets recipes by author id
     */
    @Transactional(readOnly = true)
    public RecipeCardPage findByAuthor(UUID authorId, UUID currentUserId, int page, int size) {
        return toCards(recipeSearchService.findByAuthor(authorId, page, size), currentUserId);
    }

    /**
     * searches recipes with filters
     */
    @Transactional(readOnly = true)
    public RecipeCardPage search(RecipeSearchRequest filters, UUID currentUserId) {
        return toCards(recipeSearchService.search(filters, currentUserId), currentUserId);
    }

    /**
     * searches recipes by selected ingredients
     */
    @Transactional(readOnly = true)
    public RecipeCardPage searchBySelectedIngredients(Set<Long> ingredientsId, int maxMissing, int page, int size,
                                                      UUID currentUserId) {
        return toCards(recipeSearchService.searchBySelectedIngredients(ingredientsId, maxMissing, page, size),
                currentUserId);
    }

    /**
     * searches recipes by user pantry
     */
    @Transactional(readOnly = true)
    public RecipeCardPage searchByOwnIngredients(UUID currentUserId, int maxMissing, int page, int size) {
        return toCards(recipeSearchService.searchByOwnIngredients(currentUserId, maxMissing, page, size),
                currentUserId);
    }

    /**
     * converts search page to recipe cards
     */
    private RecipeCardPage toCards(RecipeSearchPage page, UUID currentUserId) {
        List<UUID> ids = page.content().stream().map(RecipeSearchResult::id).toList();

        Map<UUID, Recipe> recipes = ids.isEmpty() ? Map.of()
                : recipeRepository.findAllById(ids).stream()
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
        return new HashSet<>(userRepository.findLikedAmong(userId, recipeIds));
    }

    /**
     * returns newest recipes
     */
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

        long totalElements = recipeRepository.count();
        long totalPages = (totalElements + size - 1) / size;
        if (offset >= totalElements) {
            return new RecipeCardPage(List.of(), totalElements, totalPages, page, size);
        }

        List<Recipe> recipes = recipeRepository.findNewest(PageRequest.of(page, size));
        List<RecipeCardResponse> content = toHomepageCards(recipes, userId);
        return new RecipeCardPage(content, totalElements, totalPages, page, size);
    }

    /**
     * returns most popular recipes
     */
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

        long totalElements = recipeRepository.count();
        long totalPages = (totalElements + size - 1) / size;
        if (offset >= totalElements) {
            return new RecipeCardPage(List.of(), totalElements, totalPages, page, size);
        }

        List<Recipe> recipes = recipeRepository.findMostPopular(PageRequest.of(page, size));
        List<RecipeCardResponse> content = toHomepageCards(recipes, userId);
        return new RecipeCardPage(content, totalElements, totalPages, page, size);
    }

    /**
     * returns recipes user can cook from pantry
     */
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

        List<Recipe> recipes = recipeRepository.findReadyToCook(userId, PageRequest.of(page, size));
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

    /**
     * likes or unlikes recipe
     */
    @Transactional
    public LikeResponse setLiked(UUID userId, UUID recipeId, boolean liked) {
        Recipe recipe = recipeRepository.findForUpdate(recipeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found"));
        int changed = liked ? userRepository.insertLikeIfAbsent(userId, recipeId)
                : userRepository.removeLike(userId, recipeId);
        int count = recipe.getFavoriteCount() == null ? 0 : recipe.getFavoriteCount();
        if (changed > 0) {
            count = liked ? count + 1 : Math.max(0, count - 1);
            recipe.setFavoriteCount(count);
        }
        return new LikeResponse(userId, recipeId, liked, count);
    }


    /**
     * returns recipes liked by user
     */
    @Transactional(readOnly = true)
    public RecipeCardPage findLikedByUser(UUID userId, int page, int size) {
        validatePage(page, size);
        List<UUID> likedIds = userRepository.findLikedRecipeIds(userId);

        int totalElements = likedIds.size();
        int fromIndex = (int) Math.min((long) page * size, totalElements);
        int toIndex = Math.min(fromIndex + size, totalElements);

        List<UUID> pageIds = likedIds.subList(fromIndex, toIndex);

        Map<UUID, Recipe> recipes = pageIds.isEmpty() ? Map.of()
                : recipeRepository.findAllById(pageIds).stream()
                .collect(Collectors.toMap(Recipe::getId, Function.identity()));

        Set<UUID> liked = new HashSet<>(pageIds);

        List<RecipeCardResponse> cards = pageIds.stream()
                .filter(recipes::containsKey)
                .map(id -> cardMapper.toCard(recipes.get(id), liked.contains(id), null))
                .toList();

        int totalPages = (int) Math.ceil((double) totalElements / size);

        return new RecipeCardPage(cards, totalElements, totalPages, page, size);
    }

    /**
     * returns recently viewed recipes for user
     */
    @Transactional(readOnly = true)
    public RecipeCardPage findRecentlyViewedByUser(UUID userId, int page, int size) {
        validatePage(page, size);
        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }

        List<UUID> viewedIds = user.getRecentlyViewed() == null
                ? List.of()
                : user.getRecentlyViewed();

        int totalElements = viewedIds.size();
        int fromIndex = (int) Math.min((long) page * size, totalElements);
        int toIndex = Math.min(fromIndex + size, totalElements);

        List<UUID> pageIds = viewedIds.subList(fromIndex, toIndex);

        Map<UUID, Recipe> recipes = pageIds.isEmpty() ? Map.of()
                : recipeRepository.findAllById(pageIds).stream()
                .collect(Collectors.toMap(Recipe::getId, Function.identity()));

        List<RecipeCardResponse> cards = pageIds.stream()
                .filter(recipes::containsKey)
                .map(id -> cardMapper.toCard(recipes.get(id), false, null))
                .toList();

        int totalPages = (int) Math.ceil((double) totalElements / size);

        return new RecipeCardPage(cards, totalElements, totalPages, page, size);
    }

    /**
     * adds recipe to recently viewed list, max 50
     */
    @Transactional
    public void addRecentlyViewed(UUID userId, UUID recipeId) {
        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found"
            );
        }

        boolean exists = recipeRepository.existsById(recipeId);

        if (!exists) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Recipe not found"
            );
        }

        List<UUID> recentlyViewed = new ArrayList<>(user.getRecentlyViewed() == null ? List.of() : user.getRecentlyViewed());

        recentlyViewed.remove(recipeId);
        recentlyViewed.add(0, recipeId);

        if (recentlyViewed.size() > 50) {
            recentlyViewed.subList(50, recentlyViewed.size()).clear();
        }

        user.setRecentlyViewed(recentlyViewed);
    }

    /**
     * deletes recipe, only author can do it
     */
    @Transactional
    public void deleteRecipe(UUID recipeId, UUID currentUserId) {
        Recipe recipe = recipeRepository.findById(recipeId).orElse(null);
        if (recipe == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found");
        }

        if (!recipe.getAuthor().getId().equals(currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own recipes");
        }

        preserveReportsForRecipe(recipeId);
        deleteReviewCommentsForRecipe(recipeId);

        userRepository.removeRecipeLikes(recipeId);
        userRepository.removeRecipeFromHistory(recipeId);
        recipeRepository.detachRemixes(recipeId);

        User author = recipe.getAuthor();
        int recipeCount = author.getNumberOfRecipes() == null ? 0 : author.getNumberOfRecipes();
        author.setNumberOfRecipes(Math.max(0, recipeCount - 1));

        recipeRepository.delete(recipe);
    }

    private void preserveReportsForRecipe(UUID recipeId) {
        reportContent.beforeRecipeDeletion(recipeId);
        Recipe recipe = recipeRepository.findById(recipeId).orElse(null);
        if (recipe.getCoverImage() != null) reportContent.beforeImageDeletion(recipe.getCoverImage().getId());
        recipe.getPhotos().forEach(image -> reportContent.beforeImageDeletion(image.getId()));
        recipe.getSteps().forEach(step -> step.getPhotos().forEach(image -> reportContent.beforeImageDeletion(image.getId())));
    }

    private void deleteReviewCommentsForRecipe(UUID recipeId) {
        List<UUID> commentImageIds = comments.findImageIdsByRecipeId(recipeId);
        commentImageIds.forEach(reportContent::beforeImageDeletion);
        comments.detachRepliesForRecipe(recipeId);
        comments.deleteImageLinksForRecipe(recipeId);
        comments.deleteAllForRecipe(recipeId);
        if (!commentImageIds.isEmpty()) images.deleteAllByIdInBatch(commentImageIds);
    }

    private void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid page or size");
        }
    }
}
