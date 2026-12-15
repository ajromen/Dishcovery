package rs.ac.uns.ftn.dishcovery.dto.report;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import rs.ac.uns.ftn.dishcovery.enums.ReportType;

public record CreateReportRequest (
    @NotBlank @Size(max=2000) String reason,
    @NotNull ReportType reportType,
    UUID recipeId,
    @Positive Long commentId,
    UUID imageId
){
    
}
