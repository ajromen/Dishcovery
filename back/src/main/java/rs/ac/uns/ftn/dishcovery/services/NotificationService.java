package rs.ac.uns.ftn.dishcovery.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.dishcovery.events.NotificationCreatedEvent;
import rs.ac.uns.ftn.dishcovery.models.Notification;
import rs.ac.uns.ftn.dishcovery.repositories.NotificationRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    public Notification createNotification(Notification notification) {

        if (notification == null) {
            throw new IllegalArgumentException("notification can't be null on creating");
        }
        if (notification.getId() != null) {
            throw new IllegalArgumentException("Id has to be null on creating");
        }

        Notification savedNotification = notificationRepository.save(notification);
        UUID userId = savedNotification.getUser().getId();
        long unreadCount = notificationRepository.countByUser_IdAndSeenFalse(userId);
        eventPublisher.publishEvent(new NotificationCreatedEvent(savedNotification, userId, unreadCount));

        return savedNotification;
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    public List<Notification> getAllNotificationsByUser(UUID id) {
        return notificationRepository.findByUser_IdOrderByCreatedAtDesc(id);
    }

    public long getUnreadNotificationsCount(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User id can't be null.");
        }
        return notificationRepository.countByUser_IdAndSeenFalse(userId);
    }

    public Notification getNotificationById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id can't be null.");
        }
        return notificationRepository.findById(id).orElse(null);
    }

    public Notification updateNotification(Long id, UUID userId, boolean seen) {
        if (id == null || userId == null) {
            throw new IllegalArgumentException("Id and user id can't be null");
        }
        Notification existing = notificationRepository.findByIdAndUser_Id(id, userId).orElse(null);
        if (existing == null) {
            throw new NoSuchElementException("Notification with this id doesn't exist.");
        }
        existing.setSeen(seen);
        return notificationRepository.save(existing);
    }

    public void deleteNotification(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id can't be null");
        }
        Notification existing = notificationRepository.findById(id).orElse(null);
        if (existing == null) {
            throw new NoSuchElementException("Notification with this id doesn't exist.");
        }
        notificationRepository.deleteById(id);
    }
}
