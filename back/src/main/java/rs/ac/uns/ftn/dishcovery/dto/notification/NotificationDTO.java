package rs.ac.uns.ftn.dishcovery.dto.notification;

import java.time.Instant;

public record NotificationDTO(
        Long id,
        String content,
        boolean seen,
        Instant createdAt,
        String targetPath
) {}
