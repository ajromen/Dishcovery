package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.dishcovery.models.Location;

import java.util.Optional;

public interface LocationRepository extends JpaRepository<Location, Long> {
    Optional<Location> findByCountryIdAndRegionIdAndCityId(Long countryId, Long regionId, Long cityId);
    Optional<Location> findByCountryIdAndRegionIdAndCityIsNull(Long countryId, Long regionId);
    Optional<Location> findByCountryIdAndRegionIsNullAndCityIsNull(Long countryId);
}