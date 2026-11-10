package rs.ac.uns.ftn.dishcovery.repositories;

import java.util.List;
import java.util.UUID;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchResult;

public interface RecipeRepository {
    List<RecipeSearchResult> search(RecipeSearchRequest filters, UUID currentUserId);
}
