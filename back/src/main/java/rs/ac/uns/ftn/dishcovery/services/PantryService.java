package rs.ac.uns.ftn.dishcovery.services;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.dishcovery.dto.pantry.*;
import rs.ac.uns.ftn.dishcovery.dto.ingredient.IngredientSuggestionResponse;
import rs.ac.uns.ftn.dishcovery.enums.UserRole;
import rs.ac.uns.ftn.dishcovery.models.*;
import rs.ac.uns.ftn.dishcovery.repositories.*;
import java.time.Clock;
import java.time.LocalDate;
import java.util.*;

/**
 * pantry service, handles user pantry entries
 */
@Service
@RequiredArgsConstructor
@Transactional
public class PantryService {
    private final PantryEntryRepository repository;
    private final IngredientLookupRepository ingredients;
    private final MeasuringUnitRepository units;
    private final UserRepository users;
    private final NotificationRepository notifications;
    private final NotificationService notificationService;
    private final Clock pantryClock;

    /**
     * returns all pantry entries for user
     */
    @Transactional(readOnly = true)
    public List<PantryEntryResponse> findAll(UUID userId) {
        return repository.findByUser_Id(userId, Sort.by("ingredient.name").ascending().and(Sort.by("id").descending()))
                .stream().map(this::response).toList();
    }

    /**
     * searches ingredients for pantry autocomplete
     */
    @Transactional(readOnly = true)
    public List<IngredientSuggestionResponse> findIngredients(String name) {
        return ingredients.findByNameContainingIgnoreCase(name.trim(), PageRequest.of(0, 50, Sort.by("name", "id")))
                .stream().map(IngredientSuggestionResponse::from).toList();
    }

    /**
     * adds ingredient to pantry
     */
    public PantryEntryResponse add(UUID userId, PantryEntryRequest request) {
        Pantry entry = new Pantry();
        entry.setUser(users.findById(userId).orElseThrow(() -> notFound("User not found")));
        apply(entry, request);
        repository.saveAndFlush(entry);
        return response(entry);
    }

    /**
     * updates pantry entry
     */
    public PantryEntryResponse update(UUID userId, Long id, PantryEntryRequest request) {
        Pantry entry = ownedEntry(userId, id);
        apply(entry, request);
        repository.flush();
        return response(entry);
    }

    /**
     * deletes pantry entry
     */
    public void delete(UUID userId, Long id) { repository.delete(ownedEntry(userId, id)); }

    /**
     * sends notification if ingredient expires today, runs every day
     */
    @Scheduled(
            cron = "${app.pantry.expiry-cron:0 0 0 * * *}",
            zone = "${app.pantry.expiry-zone:Europe/Belgrade}"
    )
    public void sendExpiryReminders() {
        LocalDate today = LocalDate.now(pantryClock);

        for (Long entryId : repository.findReminderCandidates(today, today)) {
            Pantry entry = repository.findForReminder(entryId).orElse(null);
            if (entry == null || !today.equals(entry.getExpiryDate())) continue;
            if (entry.getQuantity() != null && entry.getQuantity() <= 0) continue;

            String eventKey = "pantry-expiry:" + entry.getId() + ":" + entry.getExpiryDate();
            if (notifications.existsByEventKey(eventKey)) continue;

            Notification notification = new Notification();
            notification.setUser(entry.getUser());
            notification.setContent(entry.getIngredient().getName() + " expires today.");
            notification.setTargetPath("/profile/pantry");
            notification.setEventKey(eventKey);
            notificationService.createNotification(notification);
        }
    }

    /**
     * gets entry only if it belongs to user
     */
    private Pantry ownedEntry(UUID userId, Long id) {
        return repository.findByIdAndUser_Id(id, userId).orElseThrow(() -> notFound("Pantry entry not found"));
    }

    /**
     * sets fields from request to pantry entry
     */
    private void apply(Pantry entry, PantryEntryRequest request) {
        if (request.quantity() != null && (!Double.isFinite(request.quantity()) || request.quantity() < 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be a finite non-negative number");
        }
        entry.setIngredient(ingredients.findById(request.ingredientId()).orElseThrow(() -> notFound("Ingredient not found")));
        entry.setUnit(request.unitId() == null ? null : units.findById(request.unitId()).orElseThrow(() -> notFound("Measuring unit not found")));
        entry.setQuantity(request.quantity());
        entry.setExpiryDate(request.expiryDate());
        entry.setBrand(request.brand() == null || request.brand().isBlank() ? null : request.brand().trim());
    }

    private PantryEntryResponse response(Pantry entry) {
        MeasuringUnit unit = entry.getUnit();
        return new PantryEntryResponse(entry.getId(), entry.getIngredient().getId(), entry.getIngredient().getName(),
                entry.getQuantity(), unit == null ? null : unit.getId(), unit == null ? null : unit.getName(),
                entry.getExpiryDate(), entry.getBrand(), unit == null ? null : unit.getAbbreviation());
    }
    private ResponseStatusException notFound(String message) { return new ResponseStatusException(HttpStatus.NOT_FOUND, message); }
}
