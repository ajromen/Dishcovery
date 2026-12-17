package rs.ac.uns.ftn.dishcovery.dto.notification;

public record NotificationUpdateDTO(
        NotificationDTO notification,
        long unreadCount
) {}
