package rs.ac.uns.ftn.dishcovery.dto.report;

import java.time.Instant;
import java.util.UUID;
import rs.ac.uns.ftn.dishcovery.enums.ReportType;
import rs.ac.uns.ftn.dishcovery.enums.ReviewStatus;

public record ReportResponse(Long id, String reason, ReportType reportType,
        ReviewStatus reviewStatus, Instant reportedDate, UUID recipeId, Long commentId, UUID imageId,
        UUID authorId, String username, String targetLabel, UUID contextRecipeId, boolean contentAvailable) {}
