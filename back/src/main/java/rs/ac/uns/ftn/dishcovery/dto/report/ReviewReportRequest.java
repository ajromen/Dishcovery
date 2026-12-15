package rs.ac.uns.ftn.dishcovery.dto.report;

import jakarta.validation.constraints.NotNull;
import rs.ac.uns.ftn.dishcovery.enums.ReviewStatus;

public record ReviewReportRequest(@NotNull ReviewStatus decision) {
    
}
