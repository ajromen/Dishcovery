
package rs.ac.uns.ftn.dishcovery.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UpdateUserRequest(
        @NotBlank @Size(min = 3, max = 50) String username,
        @Size(max = 1000) String biography,
        UUID profilePictureId,
        Long locationId
) {}