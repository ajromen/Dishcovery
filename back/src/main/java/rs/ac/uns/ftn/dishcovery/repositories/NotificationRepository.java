package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.dishcovery.models.Notification;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUser_Id(UUID userId);
    List<Notification> findByUser_IdOrderByCreatedAtDesc(UUID userId);
    Optional<Notification> findByIdAndUser_Id(Long id, UUID userId);
    boolean existsByEventKey(String eventKey);
    long countByUser_IdAndSeenFalse(UUID userId);
}
