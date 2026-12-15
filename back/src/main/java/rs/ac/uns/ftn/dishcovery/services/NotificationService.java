package rs.ac.uns.ftn.dishcovery.services;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.dishcovery.repositories.NotificationRepository;
import rs.ac.uns.ftn.dishcovery.dto.report.NotificationResponse;
import java.util.*;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notifications;

    @Transactional(readOnly = true)
    public List<NotificationResponse> mine(UUID userId) {
        return notifications.findByUser_IdOrderByCreatedAtDescIdDesc(userId).stream()
                .map(n -> new NotificationResponse(n.getId(), n.getContent(), n.getCreatedAt(), n.isSeen(), n.getTargetPath())).toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount(UUID userId) { return notifications.countByUser_IdAndSeenFalse(userId); }

    @Transactional
    public void markSeen(Long id, UUID userId) {
        var notification = notifications.findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found"));
        notification.setSeen(true);
    }
}
