package rs.ac.uns.ftn.dishcovery.repositories.specifications;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import rs.ac.uns.ftn.dishcovery.models.Recipe;
import rs.ac.uns.ftn.dishcovery.models.RecipeIngredient;
import rs.ac.uns.ftn.dishcovery.models.PreparationStep;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Optional database predicates used together by Spring Data JPA's findAll method. */
public final class RecipeSpecifications {
    private RecipeSpecifications() {}

    public static Specification<Recipe> matching(
            String name, Integer minMinutes, Integer maxMinutes,
            Set<Long> dishTypes, Set<Long> diets, Set<Long> mealTypes,
            Set<Long> preparationTypes, Set<Long> excludedAllergens
    ) {
        return (recipe, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (name != null && !name.isBlank()) {
                String pattern = "%" + name.trim().toLowerCase(Locale.ROOT)
                        .replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
                predicates.add(builder.like(builder.lower(recipe.get("name")), pattern, '!'));
            }
            if (minMinutes != null) predicates.add(builder.ge(recipe.get("prepTime"), minMinutes));
            if (maxMinutes != null) predicates.add(builder.le(recipe.get("prepTime"), maxMinutes));
            if (hasValues(dishTypes)) predicates.add(recipe.get("dishType").get("id").in(dishTypes));
            if (hasValues(diets)) {
                var subquery = query.subquery(Integer.class);
                var correlated = subquery.correlate(recipe);
                var diet = correlated.join("diets");
                subquery.select(builder.literal(1)).where(diet.get("id").in(diets));
                predicates.add(builder.exists(subquery));
            }
            if (hasValues(mealTypes)) {
                var subquery = query.subquery(Integer.class);
                var correlated = subquery.correlate(recipe);
                var meal = correlated.join("mealTypes");
                subquery.select(builder.literal(1)).where(meal.get("id").in(mealTypes));
                predicates.add(builder.exists(subquery));
            }
            if (hasValues(preparationTypes)) {
                var subquery = query.subquery(Integer.class);
                var step = subquery.from(PreparationStep.class);
                subquery.select(builder.literal(1)).where(builder.equal(step.get("recipe"), recipe),
                        step.get("preparationType").get("id").in(preparationTypes));
                predicates.add(builder.exists(subquery));
            }
            if (hasValues(excludedAllergens)) {
                var subquery = query.subquery(Integer.class);
                var item = subquery.from(RecipeIngredient.class);
                var allergen = item.join("ingredient").join("allergens");
                subquery.select(builder.literal(1)).where(builder.equal(item.get("recipe"), recipe),
                        allergen.get("id").in(excludedAllergens));
                predicates.add(builder.not(builder.exists(subquery)));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static boolean hasValues(Set<Long> values) { return values != null && !values.isEmpty(); }
}
