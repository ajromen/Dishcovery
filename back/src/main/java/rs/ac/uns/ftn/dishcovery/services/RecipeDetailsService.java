package rs.ac.uns.ftn.dishcovery.services;

import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.dishcovery.dto.recipe.RecipeDetailsResponse;
import rs.ac.uns.ftn.dishcovery.models.Recipe;

import java.util.UUID;

@Service
public class RecipeDetailsService {

    private final EntityManager em;
    private final RecipeDetailsMapper mapper;

    public RecipeDetailsService(EntityManager em, RecipeDetailsMapper mapper) {
        this.em = em;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public RecipeDetailsResponse getById(UUID recipeId, UUID currentUserId) {
        Recipe recipe = em.find(Recipe.class, recipeId);
        if (recipe == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found");

        boolean liked = currentUserId != null && em.createQuery("""
                        SELECT COUNT(l) > 0 FROM User u JOIN u.likedRecipes l
                        WHERE u.id = :uid AND l = :rid
                        """, Boolean.class)
                .setParameter("uid", currentUserId)
                .setParameter("rid", recipeId)
                .getSingleResult();

        return mapper.toDetails(recipe, liked);
    }
}