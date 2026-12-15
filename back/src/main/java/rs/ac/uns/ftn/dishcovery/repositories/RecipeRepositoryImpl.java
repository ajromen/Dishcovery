package rs.ac.uns.ftn.dishcovery.repositories;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashSet;
import java.util.Locale;
import rs.ac.uns.ftn.dishcovery.enums.PreparationTimeUnit;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeSearchPage;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeSearchResult;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeSearchResult.MissingIngredient;
import rs.ac.uns.ftn.dishcovery.models.Ingredient;
import rs.ac.uns.ftn.dishcovery.models.Recipe;

@Repository
public class RecipeRepositoryImpl implements RecipeRepository {

    private final EntityManager entityManager;

    public RecipeRepositoryImpl(EntityManager entityManager){
        this.entityManager=entityManager;
    }

    @Override
    @Transactional(readOnly = true)
    public RecipeSearchPage search(RecipeSearchRequest filters, UUID currentUserId){

        validate(filters);

        Set<Long> availableIds=resolveAvailableIngredients(filters,currentUserId);

        boolean checkIngredients=availableIds!=null;

        StringBuilder jpql=new StringBuilder("""
                Select distinct r
                from Recipe r
                left join fetch r.ingredients ri
                left join fetch ri.ingredient
                where 1=1
                """);


        Map<String,Object>parameters=new HashMap<>();

        if (filters.getName() != null && !filters.getName().isBlank()) {
            jpql.append(" AND LOWER(r.name) LIKE :name ESCAPE '!' ");
            String name = filters.getName().trim().toLowerCase(Locale.ROOT)
                    .replace("!", "!!")
                    .replace("%", "!%")
                    .replace("_", "!_");
            parameters.put("name", "%" + name + "%");
        }

        if (filters.getMinPrepTime() != null) {
            jpql.append(" AND r.prepTime >= :minTime ");
            parameters.put("minTime", toMinutes(filters.getMinPrepTime(), filters.getMinPrepTimeUnit()));
        }

        if (filters.getMaxPrepTime() != null) {
            jpql.append(" AND r.prepTime <= :maxTime ");
            parameters.put("maxTime", toMinutes(filters.getMaxPrepTime(), filters.getMaxPrepTimeUnit()));
        }

        if (hasValues(filters.getDishTypeIds())) {
            jpql.append(" AND r.dishType.id IN :dishTypes");
            parameters.put("dishTypes", filters.getDishTypeIds());
        }

        if (hasValues(filters.getDietIds())) {
            jpql.append("""
                     AND EXISTS (
                        SELECT d.id
                        FROM Recipe rd JOIN rd.diets d
                        WHERE rd = r AND d.id IN :diets
                    )
                    """);

            parameters.put("diets", filters.getDietIds());
        }

        if (hasValues(filters.getMealTypeIds())) {
            jpql.append("""
                     AND EXISTS (
                        SELECT m.id
                        FROM Recipe rm JOIN rm.mealTypes m
                        WHERE rm = r AND m.id IN :mealTypes
                    )
                    """);

            parameters.put("mealTypes", filters.getMealTypeIds());
        }

        if (hasValues(filters.getPreparationTypeIds())) {
            jpql.append("""
                     AND EXISTS (
                        SELECT s.id
                        FROM PreparationStep s
                        WHERE s.recipe = r
                        AND s.preparationType.id IN :preparationTypes
                    )
                    """);

            parameters.put(
                    "preparationTypes",
                    filters.getPreparationTypeIds()
            );
        }


        if (hasValues(filters.getExcludedAllergenIds())) {
            jpql.append("""

                         AND NOT EXISTS (
                        SELECT item.id
                        FROM RecipeIngredient item
                        JOIN item.ingredient i
                        JOIN i.allergens a
                        WHERE item.recipe = r
                        AND a.id IN :allergens
                    )
                    """);

            parameters.put(
                    "allergens",
                    filters.getExcludedAllergenIds()
            );
        }

        jpql.append(" ORDER BY r.name, r.id");

        var query=entityManager.createQuery(jpql.toString(),Recipe.class);

        parameters.forEach((key,value)->query.setParameter(key, value));

        List<RecipeSearchResult> result=new ArrayList<>();

        for (Recipe recipe: query.getResultList()){
            List<MissingIngredient>missing=List.of();
            if (checkIngredients){
                 Map<Long, Ingredient> required = recipe.getIngredients()
                        .stream()
                        .map(item -> item.getIngredient())
                        .collect(Collectors.toMap(
                                Ingredient::getId,
                                ingredient -> ingredient,
                                (first, second) -> first,
                                LinkedHashMap::new
                        ));

                missing = required.values().stream()
                        .filter(i -> !availableIds.contains(i.getId()))
                        .map(i -> new MissingIngredient(
                                i.getId(),
                                i.getName()
                        ))
                        .toList();

                int maxMissing =
                        filters.getMaxMissingIngredients() == null
                                ? 0
                                : filters.getMaxMissingIngredients();

                 if (missing.size() > maxMissing) {
                    continue;
                }
            }
            result.add(new RecipeSearchResult(
                        recipe.getId(),
                        recipe.getName(),
                        recipe.getPrepTime(),
                        recipe.getRating(),
                        checkIngredients,
                        checkIngredients ? missing.isEmpty() : null,
                        checkIngredients ? missing.size() : null,
                        missing
            ));
        }



        int page = filters.getPage();
        int size = filters.getSize();
        long totalElements = result.size();
        long totalPages = (totalElements + size - 1) / size;

        long offset = (long) page * size;
        int from = (int) Math.min(offset, totalElements);
        int to = (int) Math.min((long) from + size, totalElements);

        return new RecipeSearchPage(
                List.copyOf(result.subList(from, to)),
                totalElements,
                totalPages,
                page,
                size
        );

    }

    private boolean hasValues(Set<Long>values){
        return values!=null && !values.isEmpty();
    }

    private void validate(RecipeSearchRequest filters){
        if (filters == null) {
            throw new IllegalArgumentException("Filters are mandatory");
        }
        if (filters.getPage() < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }
        if (filters.getSize() < 1 || filters.getSize() > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }
        if (filters.isUsePantry() && filters.getAvailableIngredientIds() != null) {
            throw new IllegalArgumentException("Choose manual ingredients or pantry, not both");
        }
        Integer min = toMinutes(filters.getMinPrepTime(), filters.getMinPrepTimeUnit());
        Integer max = toMinutes(filters.getMaxPrepTime(), filters.getMaxPrepTimeUnit());

        if ((min!=null && min<0)|| (max!=null && max<0)){
            throw new IllegalArgumentException("Preparation time cannot be negative");
        }

        if (min!=null && max!=null && min>max){
            throw new IllegalArgumentException("Minimum preparation time cannot exceed maximum preparation time");
        }

        if (filters.getMaxMissingIngredients()!=null&& filters.getMaxMissingIngredients()<0){
            throw new IllegalArgumentException("Missing ingredient count cannot be negative");
        }


    }

    private Set<Long> resolveAvailableIngredients(
            RecipeSearchRequest filters,
            UUID currentUserId
    ) {
        if (!filters.isUsePantry()) {
            return filters.getAvailableIngredientIds() == null
                    ? null : new HashSet<>(filters.getAvailableIngredientIds());
        }

        if (currentUserId == null) {
            throw new IllegalArgumentException(
                    "Potrebna je prijava za korišćenje evidencije."
            );
        }

        return new HashSet<>(
                entityManager.createQuery("""
                        SELECT DISTINCT p.ingredient.id
                        FROM Pantry p
                        WHERE p.user.id = :userId
                        AND (p.quantity IS NULL OR p.quantity > 0)
                        """, Long.class)
                        .setParameter("userId", currentUserId)
                        .getResultList()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public RecipeSearchPage searchBySelectedIngredients(
            Set<Long> ingredientIds, int maxMissing, int page, int size
    ) {
        if (ingredientIds == null) {
            throw new IllegalArgumentException("Selected ingredients are required; use an empty set if none are available");
        }
        RecipeSearchRequest filters = ingredientFilters(maxMissing, page, size);
        filters.setAvailableIngredientIds(new HashSet<>(ingredientIds));
        return search(filters, null);
    }

    @Override
    @Transactional(readOnly = true)
    public RecipeSearchPage searchByOwnIngredients(
            UUID currentUserId, int maxMissing, int page, int size
    ) {
        RecipeSearchRequest filters = ingredientFilters(maxMissing, page, size);
        filters.setUsePantry(true);
        return search(filters, currentUserId);
    }

    private RecipeSearchRequest ingredientFilters(int maxMissing, int page, int size) {
        RecipeSearchRequest filters = new RecipeSearchRequest();
        filters.setMaxMissingIngredients(maxMissing);
        filters.setPage(page);
        filters.setSize(size);
        return filters;
    }

    private Integer toMinutes(Integer value, PreparationTimeUnit unit) {
        if (value == null) {
            return null;
        }
        if (value < 0 || unit == null) {
            throw new IllegalArgumentException("Preparation time must be non-negative and have a unit");
        }
        try {
            return Math.multiplyExact(value, unit == PreparationTimeUnit.HOURS ? 60 : 1);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Preparation time is too large", exception);
        }
    }

    @Override
    public List<Recipe>findNewest(int page,int size){
        return entityManager.createQuery("""
                SELECT r
                FROM Recipe r
                ORDER BY r.createdAt DESC NULLS LAST, r.id ASC
                """,Recipe.class).setFirstResult(Math.toIntExact((long)page*size)).setMaxResults(size).getResultList();
    }

    @Override
    public long countRecipes(){
        return entityManager.createQuery("select count(r) from Recipe r",Long.class).getSingleResult();
    }

    @Override
    public Map<UUID,Long>findLikesCount(List<UUID>recipeIds){
        if (recipeIds.isEmpty()){
            return Map.of();
        }

        List<Object[]> rows=entityManager.createQuery("""
            SELECT recipeId, COUNT(u)
            FROM User u
            JOIN u.likedRecipes recipeId
            WHERE recipeId IN :recipeIds
            GROUP BY recipeId
        """,Object[].class).setParameter("recipeIds", recipeIds).getResultList();

        Map<UUID,Long> counts=new HashMap<>();

        for (Object[] row :rows){
            UUID recipeId=(UUID) row[0];
            Long likesCount=(Long) row[1];

            counts.put(recipeId,likesCount);
        }
        return counts;
    }
    @Override
    public List<Recipe> findMostPopular(int page,int size){
        return entityManager.createQuery("""
                SELECT r
                FROM Recipe r
                ORDER BY(
                SELECT COUNT(u)
                FROM User u
                JOIN u.likedRecipes likedRecipeId
                WHERE likedRecipeId=r.id) DESC,
                r.createdAt DESC NULLS LAST,
                r.id ASC

                """,Recipe.class).setFirstResult(Math.toIntExact((long) page*size)).setMaxResults(size).getResultList();
    }

    @Override
    public List<Recipe>findReadyToCook(UUID userId, int page,int size){

        return entityManager.createQuery("""
            SELECT r
            FROM Recipe r
            WHERE r.ingredients IS NOT EMPTY
            AND NOT EXISTS(
            SELECT ri.id
            FROM RecipeIngredient ri
            WHERE ri.recipe=r
            AND NOT EXISTS(
            SELECT p.id
            FROM Pantry p
            WHERE p.user.id=:userId
            AND p.ingredient=ri.ingredient
            AND (p.quantity IS NULL OR p.quantity > 0))) ORDER BY r.createdAt DESC NULLS LAST,r.id ASC
        """,Recipe.class).setParameter("userId", userId).setFirstResult(Math.toIntExact((long)page*size)).setMaxResults(size).getResultList();
    }

    @Override
    public long countReadyToCook(UUID userId) {
        return entityManager.createQuery("""
                SELECT COUNT(r)
                FROM Recipe r
                WHERE r.ingredients IS NOT EMPTY
                AND NOT EXISTS (
                    SELECT ri.id
                    FROM RecipeIngredient ri
                    WHERE ri.recipe = r
                    AND NOT EXISTS (
                        SELECT p.id
                        FROM Pantry p
                        WHERE p.user.id = :userId
                        AND p.ingredient = ri.ingredient
                        AND (p.quantity IS NULL OR p.quantity > 0)
                    )
                )
                """, Long.class)
            .setParameter("userId", userId)
            .getSingleResult();
    }

    @Override
    @Transactional(readOnly = true)
    public RecipeSearchPage findByAuthor(UUID authorId, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid page or size");
        }

        long total = entityManager.createQuery(
                        "SELECT COUNT(r) FROM Recipe r WHERE r.author.id = :authorId", Long.class)
                .setParameter("authorId", authorId)
                .getSingleResult();

        List<RecipeSearchResult> content = entityManager.createQuery(
                        "SELECT r FROM Recipe r WHERE r.author.id = :authorId ORDER BY r.name, r.id",
                        Recipe.class)
                .setParameter("authorId", authorId)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList()
                .stream()
                .map(r -> new RecipeSearchResult(
                        r.getId(), r.getName(), r.getPrepTime(), r.getRating(),
                        false, null, null, List.of()))
                .toList();

        return new RecipeSearchPage(content, total, (total + size - 1) / size, page, size);
    }
}
