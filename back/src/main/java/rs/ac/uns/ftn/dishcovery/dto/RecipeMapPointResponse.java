package rs.ac.uns.ftn.dishcovery.dto;

import java.util.UUID;

public record RecipeMapPointResponse(
        UUID id,
        String name,
        double latitude,
        double longitude,
        String locationName,
        boolean canPrepare
) {}
