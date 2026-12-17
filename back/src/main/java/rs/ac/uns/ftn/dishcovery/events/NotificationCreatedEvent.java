package rs.ac.uns.ftn.dishcovery.events;

import rs.ac.uns.ftn.dishcovery.models.Notification;

import java.util.UUID;

public record NotificationCreatedEvent(
        Notification notification,
        UUID userId,
        long unreadCount
) {}
