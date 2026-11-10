package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.dishcovery.models.PreparationType;

public interface PreparationTypeRepository extends JpaRepository<PreparationType, Long> {
}
