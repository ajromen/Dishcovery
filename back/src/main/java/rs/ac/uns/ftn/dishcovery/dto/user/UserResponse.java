package rs.ac.uns.ftn.dishcovery.dto.user;

import rs.ac.uns.ftn.dishcovery.enums.UserRole;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String username,
        String email,
        boolean emailVerified,
        String biography,
        Integer numberOfRecipes,
        UserRole role,
        UUID profilePictureId,
        Long locationId,
        LocationResponse location
) {}