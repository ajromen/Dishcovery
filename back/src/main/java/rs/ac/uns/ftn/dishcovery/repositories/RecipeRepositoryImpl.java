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
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchResult;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchResult.MissingIngredient;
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
    public List<RecipeSearchResult> search(RecipeSearchRequest filters, UUID currentUserId){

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
            parameters.put("minTime", filters.getMinPrepTime());
        }

        if (filters.getMaxPrepTime() != null) {
            jpql.append(" AND r.prepTime <= :maxTime ");
            parameters.put("maxTime", filters.getMaxPrepTime());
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



        return result;

    }

    private boolean hasValues(Set<Long>values){
        return values!=null && !values.isEmpty();
    }

    private void validate(RecipeSearchRequest filters){
        if (filters == null) {
            throw new IllegalArgumentException("Filteri su obavezni.");
        }
        if (filters.isUsePantry() && filters.getAvailableIngredientIds() != null) {
            throw new IllegalArgumentException("Izaberi ručni unos ili ličnu evidenciju.");
        }
        Integer min=filters.getMinPrepTime();
        Integer max=filters.getMaxPrepTime();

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
                        AND p.quantity > 0
                        """, Long.class)
                        .setParameter("userId", currentUserId)
                        .getResultList()
        );
    }
}
