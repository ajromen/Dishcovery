package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.dishcovery.models.IngredientCategory;

public interface IngredientCategoryRepository extends JpaRepository<IngredientCategory, Long> {
}
