package rs.ac.uns.ftn.dishcovery.dto;

import java.util.List;
import java.util.UUID;

public record RecipeMapPointResponse(
        UUID id,
        String name,
        UUID coverImageId,
        String authorName,
        String dishTypeName,
        List<String> mealTypeNames,
        Integer prepTime,
        double rating,
        int rateCount,
        Double latitude,
        Double longitude,
        String locationName,
        String countryName,
        String regionName,
        Double authorLatitude,
        Double authorLongitude,
        String authorLocationName,
        String authorCountryName,
        String authorRegionName,
        boolean canPrepare
) {}
