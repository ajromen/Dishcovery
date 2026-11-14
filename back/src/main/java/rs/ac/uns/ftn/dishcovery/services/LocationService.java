package rs.ac.uns.ftn.dishcovery.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.dishcovery.models.*;
import rs.ac.uns.ftn.dishcovery.repositories.*;

@Service
@RequiredArgsConstructor
public class LocationService {

    private final CountryRepository countryRepository;
    private final RegionRepository regionRepository;
    private final CityRepository cityRepository;
    private final LocationRepository locationRepository;

    @Transactional
    public Location resolveOrCreate(String countryName, String regionName, String cityName) {
        String countryN = countryName.trim();
        String regionN = regionName.trim();
        String cityN = (cityName == null || cityName.isBlank()) ? null : cityName.trim();

        Country country = countryRepository.findByName(countryN)
                .orElseGet(() -> countryRepository.save(new Country(countryN)));

        Region region = regionRepository.findByNameAndCountryId(regionN, country.getId())
                .orElseGet(() -> regionRepository.save(new Region(regionN, country)));

        if (cityN == null) {
            return locationRepository
                    .findByCountryIdAndRegionIdAndCityIsNull(country.getId(), region.getId())
                    .orElseGet(() -> locationRepository.save(new Location(country, region, null)));
        }

        City city = cityRepository.findByNameAndRegionId(cityN, region.getId())
                .orElseGet(() -> cityRepository.save(new City(cityN, region)));

        return locationRepository
                .findByCountryIdAndRegionIdAndCityId(country.getId(), region.getId(), city.getId())
                .orElseGet(() -> locationRepository.save(new Location(country, region, city)));
    }
}