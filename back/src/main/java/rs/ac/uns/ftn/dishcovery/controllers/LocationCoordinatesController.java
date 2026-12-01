package rs.ac.uns.ftn.dishcovery.controllers;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.dishcovery.dto.LocationCoordinatesRequest;
import rs.ac.uns.ftn.dishcovery.dto.LocationCoordinatesResponse;
import rs.ac.uns.ftn.dishcovery.services.LocationCoordinatesService;

@RestController
@RequestMapping("/api/admin/locations")
@PreAuthorize("hasRole('ADMIN')")
public class LocationCoordinatesController {
    private final LocationCoordinatesService service;

    public LocationCoordinatesController(LocationCoordinatesService service) {
        this.service = service;
    }

    @PutMapping("/{id}/coordinates")
    public LocationCoordinatesResponse update(@PathVariable Long id,
            @Valid @RequestBody LocationCoordinatesRequest request) {
        return service.update(id, request);
    }
}
