package rs.ac.uns.ftn.dishcovery.dto.request;

import rs.ac.uns.ftn.dishcovery.enums.RequestType;
import rs.ac.uns.ftn.dishcovery.enums.ReviewStatus;
import rs.ac.uns.ftn.dishcovery.models.AdditionRequest;

import java.time.Instant;

public record AdditionRequestResponse(
        Long id,
        String proposedName,
        String explanation,
        RequestType requestType,
        ReviewStatus reviewStatus,
        Instant requestedDate
) {
    public static AdditionRequestResponse from(AdditionRequest request) {
        return new AdditionRequestResponse(
                request.getId(),
                request.getProposedName(),
                request.getExplanation(),
                request.getRequestType(),
                request.getReviewStatus(),
                request.getRequestedDate()
        );
    }
}
