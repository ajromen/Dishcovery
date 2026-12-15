package rs.ac.uns.ftn.dishcovery.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.dishcovery.models.Notification;
import rs.ac.uns.ftn.dishcovery.repositories.*;
import java.time.*;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class PantryExpiryService {
    private final PantryEntryRepository pantry;
    private final NotificationRepository notifications;
    private final Clock pantryClock;

    @Transactional
    public void notifyIfDue(Long entryId) {
        var entry = pantry.findForReminder(entryId).orElse(null);
        if (entry == null || entry.getExpiryDate() == null || (entry.getQuantity() != null && entry.getQuantity() <= 0)) return;
        LocalDate today = LocalDate.now(pantryClock);
        long days = ChronoUnit.DAYS.between(today, entry.getExpiryDate());
        if (days < 0 || days > 7) return;
        String key = "pantry-expiry:" + entry.getId() + ":" + entry.getIngredient().getId() + ":" + entry.getExpiryDate();
        if (notifications.existsByEventKey(key)) return;
        Notification notification = new Notification();
        notification.setUser(entry.getUser());
        notification.setEventKey(key);
        notification.setTargetPath("/profile/pantry");
        String name = entry.getIngredient().getName();
        if (entry.getBrand() != null) name += " (" + entry.getBrand() + ")";
        notification.setContent("Pantry reminder: " + name + (days == 0 ? " expires today" : " expires in " + days + (days == 1 ? " day" : " days"))
                + " (" + entry.getExpiryDate() + ").");
        notifications.saveAndFlush(notification);
    }
}
