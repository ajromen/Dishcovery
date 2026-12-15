package rs.ac.uns.ftn.dishcovery.dto.report;
import java.time.Instant;
public record NotificationResponse(Long id, String content, Instant createdAt, boolean seen, String targetPath) {}
