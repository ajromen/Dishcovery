package rs.ac.uns.ftn.dishcovery.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.scheduling.annotation.EnableScheduling;
import java.time.*;

@Configuration
@EnableScheduling
public class PantryReminderConfiguration {
    @Bean
    public Clock pantryClock(@Value("${app.pantry.expiry-zone:Europe/Belgrade}") String zone) {
        return Clock.system(ZoneId.of(zone));
    }
}
