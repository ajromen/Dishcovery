package rs.ac.uns.ftn.dishcovery.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import rs.ac.uns.ftn.dishcovery.repositories.ShoppingListRepository;

import java.time.LocalDateTime;

@Component
public class ShoppingListReminderScheduler {
    private static final Logger log = LoggerFactory.getLogger(ShoppingListReminderScheduler.class);
    private final ShoppingListRepository shoppingLists;
    private final ShoppingListReminderService reminders;

    public ShoppingListReminderScheduler(ShoppingListRepository shoppingLists, ShoppingListReminderService reminders) {
        this.shoppingLists = shoppingLists;
        this.reminders = reminders;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        sendDueReminders();
    }

    @Scheduled(fixedDelayString = "${app.shopping.reminder-check-ms:30000}")
    public void sendDueReminders() {
        LocalDateTime now = reminders.currentTime();
        for (Long id : shoppingLists.findDueReminderIds(now.toLocalDate(), now.toLocalTime())) {
            try {
                reminders.sendIfDue(id);
            } catch (RuntimeException exception) {
                log.warn("Could not send shopping reminder for list {}", id, exception);
            }
        }
    }
}
