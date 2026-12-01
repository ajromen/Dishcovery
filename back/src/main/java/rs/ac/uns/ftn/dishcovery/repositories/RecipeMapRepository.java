package rs.ac.uns.ftn.dishcovery.repositories;

import java.util.List;
import rs.ac.uns.ftn.dishcovery.models.Recipe;

public interface RecipeMapRepository {
    List<Recipe> findLocatedRecipes();
}
