package rs.ac.uns.ftn.dishcovery.dto.image;


import java.time.Instant;
import java.util.UUID;

public record ImageResponse(
        UUID id,
        String fileName,
        String contentType,
        Long sizeBytes,
        Instant uploadedAt
) {}