package rs.ac.uns.ftn.dishcovery.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.dishcovery.dto.request.AdditionRequestCreateRequest;
import rs.ac.uns.ftn.dishcovery.dto.request.AdditionRequestResponse;
import rs.ac.uns.ftn.dishcovery.services.AdditionRequestService;
import rs.ac.uns.ftn.dishcovery.services.CurrentUserService;

import java.security.Principal;

@RestController
@RequestMapping("/api/addition-requests")
@RequiredArgsConstructor
public class AdditionRequestSubmissionController {

    private final AdditionRequestService additionRequestService;
    private final CurrentUserService currentUserService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdditionRequestResponse create(@Valid @RequestBody AdditionRequestCreateRequest request,
                                          Principal principal) {
        return AdditionRequestResponse.from(
                additionRequestService.createRequest(
                        request.proposedName(),
                        request.explanation(),
                        request.requestType(),
                        currentUserService.requireUserId(principal)
                )
        );
    }
}
