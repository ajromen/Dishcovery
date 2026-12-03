package rs.ac.uns.ftn.dishcovery.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import rs.ac.uns.ftn.dishcovery.dto.user.UpdateLocationRequest;
import rs.ac.uns.ftn.dishcovery.dto.user.UpdateUserRequest;
import rs.ac.uns.ftn.dishcovery.dto.user.UserResponse;
import rs.ac.uns.ftn.dishcovery.services.UserService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> findAll() {
        return userService.findAll();
    }

    @GetMapping("/{id}")
    public UserResponse findById(@PathVariable UUID id) {
        return userService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("#id.toString() == authentication.name or hasRole('ADMIN')")
    public UserResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateUserRequest request) {
        return userService.update(id, request);
    }

    @PutMapping("/{id}/location")
    @PreAuthorize("#id.toString() == authentication.name or hasRole('ADMIN')")
    public UserResponse updateLocation(@PathVariable UUID id, @Valid @RequestBody UpdateLocationRequest request) {
        return userService.updateLocation(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("#id.toString() == authentication.name or hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping(value = "/{id}/profile-picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("#id.toString() == authentication.name or hasRole('ADMIN')")
    public UserResponse setProfilePicture(@PathVariable UUID id,
                                          @RequestParam("file") MultipartFile file) {
        return userService.setProfilePicture(id, file);
    }

    @DeleteMapping("/{id}/profile-picture")
    @PreAuthorize("#id.toString() == authentication.name or hasRole('ADMIN')")
    public UserResponse deleteProfilePicture(@PathVariable UUID id) {
        return userService.deleteProfilePicture(id);
    }
}