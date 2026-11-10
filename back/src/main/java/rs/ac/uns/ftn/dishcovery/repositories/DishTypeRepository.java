package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.dishcovery.models.DishType;

public interface DishTypeRepository extends JpaRepository<DishType, Long> {
}
