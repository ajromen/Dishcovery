package rs.ac.uns.ftn.dishcovery.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateLocationRequest(
        @NotBlank @Size(max = 100) String country,
        @Size(max = 100) String region,
        @Size(max = 100) String city) {}