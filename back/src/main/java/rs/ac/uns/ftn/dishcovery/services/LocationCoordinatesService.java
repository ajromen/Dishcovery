package rs.ac.uns.ftn.dishcovery.services;

import rs.ac.uns.ftn.dishcovery.repositories.LocationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.dishcovery.dto.LocationCoordinatesRequest;
import rs.ac.uns.ftn.dishcovery.dto.LocationCoordinatesResponse;
import rs.ac.uns.ftn.dishcovery.models.Location;

@Service
public class LocationCoordinatesService {
    private final LocationRepository locationRepository;

    public LocationCoordinatesService(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    @Transactional
    public LocationCoordinatesResponse update(Long id, LocationCoordinatesRequest request) {
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location not found"));
        location.setLatitude(request.latitude());
        location.setLongitude(request.longitude());
        return new LocationCoordinatesResponse(id, location.getLatitude(), location.getLongitude());
    }
}
