package rs.ac.uns.ftn.dishcovery.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.dishcovery.models.AdditionRequest;
import rs.ac.uns.ftn.dishcovery.services.AdditionRequestService;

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
    public List<AdditionRequest> getPendingRequests() {
        return additionRequestService.getPendingRequests();
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<AdditionRequest> approveRequest(@PathVariable Long id) {
        Optional<AdditionRequest> request = additionRequestService.approveRequest(id);
        if (request.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(request.get());
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<AdditionRequest> rejectRequest(@PathVariable Long id) {
        Optional<AdditionRequest> request = additionRequestService.rejectRequest(id);
        if (request.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(request.get());
    }
}
