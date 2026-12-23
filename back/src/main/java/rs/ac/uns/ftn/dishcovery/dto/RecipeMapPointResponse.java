package rs.ac.uns.ftn.dishcovery.dto;

import java.util.UUID;

public record RecipeMapPointResponse(
        UUID id,
        String name,
        UUID coverImageId,
        String authorName,
        String dishTypeName,
        double rating,
        int rateCount,
        double latitude,
        double longitude,
        String locationName,
        boolean canPrepare
) {}
