package rs.ac.uns.ftn.dishcovery.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import rs.ac.uns.ftn.dishcovery.enums.RequestType;

public record AdditionRequestCreateRequest(
        @NotBlank @Size(max = 200) String proposedName,
        @Size(max = 2000) String explanation,
        @NotNull RequestType requestType
) {
}
