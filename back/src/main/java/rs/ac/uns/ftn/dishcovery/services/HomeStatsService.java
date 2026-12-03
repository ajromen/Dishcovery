package rs.ac.uns.ftn.dishcovery.services;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rs.ac.uns.ftn.dishcovery.dto.HomeStatsResponse;
import rs.ac.uns.ftn.dishcovery.repositories.PantryRepository;
import rs.ac.uns.ftn.dishcovery.repositories.RecipeRepository;
import rs.ac.uns.ftn.dishcovery.repositories.UserRepository;

@Service
public class HomeStatsService {

    private final PantryRepository pantryRepository;
    private final UserRepository userRepository;
    private final RecipeRepository recipeRepository;

    public HomeStatsService(
            PantryRepository pantryRepository,
            UserRepository userRepository,
            RecipeRepository recipeRepository
    ) {
        this.pantryRepository = pantryRepository;
        this.userRepository = userRepository;
        this.recipeRepository = recipeRepository;
    }

    @Transactional(readOnly = true)
    public HomeStatsResponse getStats(UUID userId) {
        long pantryCount =
                pantryRepository.countAvailableIngredients(userId);

        long savedCount =
                userRepository.countSavedRecipes(userId);

        long readyCount =
                recipeRepository.countReadyToCook(userId);

        return new HomeStatsResponse(
                pantryCount,
                savedCount,
                readyCount
        );
    }
}