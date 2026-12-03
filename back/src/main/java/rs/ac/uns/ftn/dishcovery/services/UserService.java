package rs.ac.uns.ftn.dishcovery.services;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.dishcovery.dto.user.LocationResponse;
import rs.ac.uns.ftn.dishcovery.dto.user.UpdateLocationRequest;
import rs.ac.uns.ftn.dishcovery.dto.user.UpdateUserRequest;
import rs.ac.uns.ftn.dishcovery.dto.user.UserResponse;
import rs.ac.uns.ftn.dishcovery.models.Location;
import rs.ac.uns.ftn.dishcovery.models.User;
import rs.ac.uns.ftn.dishcovery.repositories.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final ImageRepository imageRepository;
    private final LocationRepository locationRepository;
    private final LocationService locationService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final EmailTokenRepository emailTokenRepository;
    private final ImageService imageService;
    private final EntityManager em;


    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(UUID id) {
        return toResponse(getUser(id));
    }

    public UserResponse update(UUID id, UpdateUserRequest request) {
        User user = getUser(id);

        if (!user.getUsername().equals(request.username())
                && userRepository.existsByUsername(request.username()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");

        user.setUsername(request.username());
        user.setBiography(request.biography());

        user.setProfilePicture(request.profilePictureId() == null
                ? null
                : imageRepository.findById(request.profilePictureId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found")));

        user.setLocation(request.locationId() == null
                ? null
                : locationRepository.findById(request.locationId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location not found")));

        return toResponse(userRepository.save(user));
    }

    public UserResponse updateLocation(UUID id, UpdateLocationRequest request) {
        User user = getUser(id);
        user.setLocation(locationService.resolveOrCreate(
                request.country(), request.region(), request.city()));
        return toResponse(userRepository.save(user));
    }

    public void delete(UUID id) {
        User user = getUser(id);

        refreshTokenRepository.deleteAllByUser(user);
        emailTokenRepository.deleteAllByUser(user);
        userRepository.delete(user);
    }

    private User getUser(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private UserResponse toResponse(User user) {
        Location location = user.getLocation();
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.isEmailVerified(),
                user.getBiography(),
                user.getNumberOfRecipes(),
                user.getRole(),
                user.getProfilePicture() != null ? user.getProfilePicture().getId() : null,
                location != null ? location.getId() : null,
                toLocationResponse(location)
        );
    }

    private LocationResponse toLocationResponse(Location location) {
        if (location == null) return null;
        return new LocationResponse(
                location.getId(),
                location.getCountry().getName(),
                location.getRegion() != null ? location.getRegion().getName() : null,
                location.getCity() != null ? location.getCity().getName() : null
        );
    }

    public UserResponse setProfilePicture(UUID id, MultipartFile file) {
        User user = getUser(id);
        user.setProfilePicture(imageService.store(file));
        return toResponse(userRepository.save(user));
    }

    public UserResponse deleteProfilePicture(UUID id) {
        User user = getUser(id);
        user.setProfilePicture(null);
        return toResponse(userRepository.save(user));
    }
}