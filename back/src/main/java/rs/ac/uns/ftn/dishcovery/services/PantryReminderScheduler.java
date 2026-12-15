package rs.ac.uns.ftn.dishcovery.services;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import rs.ac.uns.ftn.dishcovery.repositories.PantryEntryRepository;
import java.time.*;

@Component
@RequiredArgsConstructor
public class PantryReminderScheduler {
    private static final Logger log = LoggerFactory.getLogger(PantryReminderScheduler.class);
    private final PantryEntryRepository pantry;
    private final PantryExpiryService reminders;
    private final Clock pantryClock;

    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() { sendDueReminders(); }

    @Scheduled(cron = "${app.pantry.expiry-cron:0 0 9 * * *}", zone = "${app.pantry.expiry-zone:Europe/Belgrade}")
    public void sendDueReminders() {
        LocalDate today = LocalDate.now(pantryClock);
        for (Long id : pantry.findReminderCandidates(today, today.plusDays(7))) {
            try { reminders.notifyIfDue(id); }
            catch (RuntimeException exception) { log.warn("Could not send expiry reminder for pantry entry {}", id, exception); }
        }
    }
}
