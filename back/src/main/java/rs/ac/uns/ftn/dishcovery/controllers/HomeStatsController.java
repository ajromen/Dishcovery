package rs.ac.uns.ftn.dishcovery.controllers;

import java.security.Principal;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import rs.ac.uns.ftn.dishcovery.dto.HomeStatsResponse;
import rs.ac.uns.ftn.dishcovery.services.CurrentUserService;
import rs.ac.uns.ftn.dishcovery.services.HomeStatsService;

@RestController
@RequestMapping("/api/home")
public class HomeStatsController {

    private final HomeStatsService homeStatsService;
    private final CurrentUserService currentUserService;

    public HomeStatsController(
            HomeStatsService homeStatsService,
            CurrentUserService currentUserService
    ) {
        this.homeStatsService = homeStatsService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/stats")
    public HomeStatsResponse getStats(Principal principal) {
        UUID userId = currentUserService.requireUserId(principal);

        return homeStatsService.getStats(userId);
    }
}