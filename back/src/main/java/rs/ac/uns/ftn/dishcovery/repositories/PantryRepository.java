package rs.ac.uns.ftn.dishcovery.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import rs.ac.uns.ftn.dishcovery.models.Pantry;

public interface PantryRepository {
    List<Pantry> findByUserId(UUID userId);
    Optional<Pantry> findByIdAndUserId(Long id, UUID userId);
    void save(Pantry entry);
    void delete(Pantry entry);
    List<Long>findAvailableIngredientsIds(UUID userId);
    long countAvailableIngredients(UUID userId);
}
