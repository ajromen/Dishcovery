package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.dishcovery.models.MealType;

public interface MealTypeRepository extends JpaRepository<MealType, Long> {
}
