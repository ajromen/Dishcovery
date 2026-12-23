package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.dishcovery.models.Notification;
import rs.ac.uns.ftn.dishcovery.models.ShoppingList;
import rs.ac.uns.ftn.dishcovery.repositories.NotificationRepository;
import rs.ac.uns.ftn.dishcovery.repositories.ShoppingListRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service
public class ShoppingListReminderService {
    private final ShoppingListRepository shoppingLists;
    private final NotificationRepository notifications;
    private final NotificationService notificationService;
    private final Clock clock;

    public ShoppingListReminderService(
            ShoppingListRepository shoppingLists,
            NotificationRepository notifications,
            NotificationService notificationService,
            Clock pantryClock,
            @Value("${app.shopping.reminder-zone:Europe/Belgrade}") String zone
    ) {
        this.shoppingLists = shoppingLists;
        this.notifications = notifications;
        this.notificationService = notificationService;
        this.clock = pantryClock.withZone(ZoneId.of(zone));
    }

    public LocalDateTime currentTime() {
        return LocalDateTime.now(clock);
    }

    @Transactional
    public void sendIfDue(Long listId) {
        ShoppingList shoppingList = shoppingLists.findForReminder(listId).orElse(null);
        if (shoppingList == null || Boolean.TRUE.equals(shoppingList.getArchived())
                || shoppingList.isReminderSent() || shoppingList.getShoppingDate() == null
                || shoppingList.getShoppingTime() == null) {
            return;
        }
        LocalDateTime scheduled = LocalDateTime.of(shoppingList.getShoppingDate(), shoppingList.getShoppingTime());
        if (scheduled.isAfter(currentTime())) return;

        String eventKey = "shopping-reminder:" + shoppingList.getId() + ":" + scheduled;
        if (!notifications.existsByEventKey(eventKey)) {
            Notification notification = new Notification();
            notification.setUser(shoppingList.getUser());
            notification.setEventKey(eventKey);
            notification.setTargetPath("/profile/shopping-lists/" + shoppingList.getId());
            notification.setContent("Shopping reminder: " + shoppingList.getName() + " is planned for "
                    + scheduled.format(DateTimeFormatter.ofPattern("dd.MM.yyyy 'at' HH:mm")) + ".");
            // Existing notification service publishes the WebSocket update after commit.
            notificationService.createNotification(notification);
        }
        shoppingList.setReminderSent(true);
    }
}
