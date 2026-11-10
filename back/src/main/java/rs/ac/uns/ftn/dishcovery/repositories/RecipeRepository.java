package rs.ac.uns.ftn.dishcovery.repositories;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import rs.ac.uns.ftn.dishcovery.models.Recipe;
import rs.ac.uns.ftn.dishcovery.dto.RecipeSearchRequest;
import rs.ac.uns.ftn.dishcovery.models.*;

public interface RecipeRepository  {
    List<Recipe> search(RecipeSearchRequest filters, UUID currentUserId);
    
   
}
