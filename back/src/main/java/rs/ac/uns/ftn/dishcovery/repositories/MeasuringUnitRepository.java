package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.dishcovery.models.MeasuringUnit;

import java.util.List;

public interface MeasuringUnitRepository extends JpaRepository<MeasuringUnit, Long> {
    List<MeasuringUnit> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);

    boolean existsByAbbreviationIgnoreCase(String abbreviation);
}
