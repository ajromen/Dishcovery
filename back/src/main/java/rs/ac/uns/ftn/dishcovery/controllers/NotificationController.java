package rs.ac.uns.ftn.dishcovery.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.dishcovery.dto.notification.NewNotificationDto;
import rs.ac.uns.ftn.dishcovery.dto.notification.NotificationDTO;
import rs.ac.uns.ftn.dishcovery.dto.notification.NotificationUpdateDTO;
import rs.ac.uns.ftn.dishcovery.events.NotificationCreatedEvent;
import rs.ac.uns.ftn.dishcovery.models.Notification;
import rs.ac.uns.ftn.dishcovery.services.CurrentUserService;
import rs.ac.uns.ftn.dishcovery.services.NotificationService;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private CurrentUserService currentUserService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void sendNotificationUpdate(NotificationCreatedEvent event) {
        NotificationUpdateDTO update = new NotificationUpdateDTO(
                toDTO(event.notification()),
                event.unreadCount()
        );
        messagingTemplate.convertAndSendToUser(
                event.userId().toString(), "/queue/notifications", update
        );
    }

    @GetMapping
    public ResponseEntity<List<NotificationDTO>> getAllNotificationsForUser(Principal principal) {
        UUID userId = currentUserService.requireUserId(principal);
        List<Notification> notifications = notificationService.getAllNotificationsByUser(userId);
        List<NotificationDTO> notificationList = new ArrayList<>();

        for (Notification notification : notifications) {
            notificationList.add(toDTO(notification));
        }

        return new ResponseEntity<>(notificationList, HttpStatus.OK);
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadNotificationsCount(Principal principal) {
        UUID userId = currentUserService.requireUserId(principal);
        long unreadCount = notificationService.getUnreadNotificationsCount(userId);
        return new ResponseEntity<>(unreadCount, HttpStatus.OK);
    }

    /*
    @GetMapping("/{id}")
    public ResponseEntity<?> getNotificationById(@PathVariable("id") Long id) {
        try {
            Notification notification = notificationService.getNotificationById(id);
            if (notification == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(toDTO(notification), HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
    */

    @PutMapping("/{id}")
    public ResponseEntity<?> updateNotification(@PathVariable("id") Long id,
                                                @RequestBody NewNotificationDto dto,
                                                Principal principal) {
        try {
            if (dto == null) {
                return new ResponseEntity<>("Request body can't be null", HttpStatus.BAD_REQUEST);
            }
            UUID userId = currentUserService.requireUserId(principal);
            Notification notification = notificationService.updateNotification(id, userId, dto.seen());
            return new ResponseEntity<>(toDTO(notification), HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (NoSuchElementException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    private NotificationDTO toDTO(Notification notification) {
        return new NotificationDTO(
                notification.getId(),
                notification.getContent(),
                notification.isSeen(),
                notification.getCreatedAt(),
                notification.getTargetPath()
        );
    }
}
