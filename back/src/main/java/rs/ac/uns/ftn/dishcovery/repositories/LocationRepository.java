package rs.ac.uns.ftn.dishcovery.repositories;


import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.dishcovery.models.Location;

public interface LocationRepository extends JpaRepository<Location, Long> {
}