package rs.ac.uns.ftn.dishcovery.controllers;

import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ac.uns.ftn.dishcovery.dto.RecipeMapPointResponse;
import rs.ac.uns.ftn.dishcovery.services.CurrentUserService;
import rs.ac.uns.ftn.dishcovery.services.RecipeMapService;

@RestController
@RequestMapping("/api/home/map")
public class RecipeMapController {
    private final RecipeMapService mapService;
    private final CurrentUserService currentUserService;

    public RecipeMapController(RecipeMapService mapService, CurrentUserService currentUserService) {
        this.mapService = mapService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public List<RecipeMapPointResponse> getRecipes(Principal principal) {
        return mapService.getRecipes(currentUserService.requireUserId(principal));
    }
}
