package rs.ac.uns.ftn.dishcovery.dto.admin;

import rs.ac.uns.ftn.dishcovery.enums.RequestType;

public record AdditionRequestResponse(
        Long id,
        String proposedName,
        String explanation,
        RequestType requestType
) {}
