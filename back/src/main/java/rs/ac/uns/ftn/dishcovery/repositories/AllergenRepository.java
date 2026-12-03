package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.dishcovery.models.Allergen;

public interface AllergenRepository extends JpaRepository<Allergen, Long> {
    
}
