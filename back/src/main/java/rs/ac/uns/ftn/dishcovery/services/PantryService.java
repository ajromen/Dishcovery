package rs.ac.uns.ftn.dishcovery.services;

import java.util.List;
import java.util.UUID;
import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.dishcovery.dto.pantry.PantryEntryRequest;
import rs.ac.uns.ftn.dishcovery.dto.pantry.PantryEntryResponse;
import rs.ac.uns.ftn.dishcovery.models.*;
import rs.ac.uns.ftn.dishcovery.repositories.PantryRepository;
import rs.ac.uns.ftn.dishcovery.repositories.RecipeRepository;

@Service
@Transactional
public class PantryService {
    private final PantryRepository repository;
    private final EntityManager entityManager;

    public PantryService(PantryRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<PantryEntryResponse> findAll(UUID userId) {
        return repository.findByUserId(userId).stream().map(this::response).toList();
    }

    public PantryEntryResponse add(UUID userId, PantryEntryRequest request) {
        Pantry entry = new Pantry();
        entry.setUser(require(User.class, userId));
        apply(entry, request);
        repository.save(entry);
        return response(entry);
    }

    public PantryEntryResponse update(UUID userId, Long id, PantryEntryRequest request) {
        Pantry entry = ownedEntry(userId, id);
        apply(entry, request);
        return response(entry);
    }

    public void delete(UUID userId, Long id) {
        repository.delete(ownedEntry(userId, id));
    }

    private Pantry ownedEntry(UUID userId, Long id) {
        return repository.findByIdAndUserId(id, userId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Pantry entry not found"));
    }

    private void apply(Pantry entry, PantryEntryRequest request) {
        entry.setIngredient(require(Ingredient.class, request.ingredientId()));
        entry.setUnit(request.unitId() == null ? null : require(MeasuringUnit.class, request.unitId()));
        entry.setQuantity(request.quantity());
        entry.setExpiryDate(request.expiryDate());
    }

    private <T> T require(Class<T> type, Object id) {
        T value = entityManager.find(type, id);
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, type.getSimpleName() + " not found");
        }
        return value;
    }

    private PantryEntryResponse response(Pantry entry) {
        MeasuringUnit unit = entry.getUnit();
        return new PantryEntryResponse(entry.getId(), entry.getIngredient().getId(),
                entry.getIngredient().getName(), entry.getQuantity(),
                unit == null ? null : unit.getId(), unit == null ? null : unit.getName(),
                entry.getExpiryDate());
    }
}
