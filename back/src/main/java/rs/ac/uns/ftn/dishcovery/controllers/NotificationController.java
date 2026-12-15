package rs.ac.uns.ftn.dishcovery.controllers;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.dishcovery.services.*;
import rs.ac.uns.ftn.dishcovery.dto.report.NotificationResponse;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notifications;
    private final CurrentUserService currentUser;

    @GetMapping
    public List<NotificationResponse> mine(Principal principal) { return notifications.mine(currentUser.requireUserId(principal)); }

    @GetMapping("/unread-count")
    public long count(Principal principal) { return notifications.unreadCount(currentUser.requireUserId(principal)); }

    @PatchMapping("/{id}/seen")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void seen(@PathVariable Long id, Principal principal) { notifications.markSeen(id, currentUser.requireUserId(principal)); }
}
