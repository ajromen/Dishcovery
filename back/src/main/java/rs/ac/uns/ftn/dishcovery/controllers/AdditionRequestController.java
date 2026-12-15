package rs.ac.uns.ftn.dishcovery.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.dishcovery.dto.admin.AdditionRequestResponse;
import rs.ac.uns.ftn.dishcovery.models.AdditionRequest;
import rs.ac.uns.ftn.dishcovery.services.AdditionRequestService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/addition-requests")
public class AdditionRequestController {

    private final AdditionRequestService additionRequestService;

    public AdditionRequestController(AdditionRequestService additionRequestService) {
        this.additionRequestService = additionRequestService;
    }


    @GetMapping
    public ResponseEntity<List<AdditionRequestResponse>> getPendingRequests() {
        List<AdditionRequest> entities = additionRequestService.getPendingRequests();
        List<AdditionRequestResponse> requests = new ArrayList<>();
        for (AdditionRequest request : entities) {
            requests.add(toResponse(request));
        }
        return new ResponseEntity<>(requests, HttpStatus.OK);
    }


    @PostMapping("/{id}/approve")
    public ResponseEntity<AdditionRequestResponse> approveRequest(@PathVariable Long id) {
        Optional<AdditionRequest> request = additionRequestService.approveRequest(id);
        if (request.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(toResponse(request.get()));
    }


    @PostMapping("/{id}/reject")
    public ResponseEntity<AdditionRequestResponse> rejectRequest(@PathVariable Long id) {
        Optional<AdditionRequest> request = additionRequestService.rejectRequest(id);
        if (request.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(toResponse(request.get()));
    }

    
    private AdditionRequestResponse toResponse(AdditionRequest request) {
        return new AdditionRequestResponse(
                request.getId(),
                request.getProposedName(),
                request.getExplanation(),
                request.getRequestType()
        );
    }
}
