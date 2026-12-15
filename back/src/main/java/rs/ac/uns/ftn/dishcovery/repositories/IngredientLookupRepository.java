package rs.ac.uns.ftn.dishcovery.repositories;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.dishcovery.models.Ingredient;
import java.util.List;
public interface IngredientLookupRepository extends JpaRepository<Ingredient, Long> {
    List<Ingredient> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
