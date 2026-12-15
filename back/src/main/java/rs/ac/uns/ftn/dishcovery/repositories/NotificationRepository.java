package rs.ac.uns.ftn.dishcovery.repositories;
import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.dishcovery.models.Notification;
import java.util.*;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    boolean existsByEventKey(String eventKey);
    List<Notification> findByUser_IdOrderByCreatedAtDescIdDesc(UUID userId);
    long countByUser_IdAndSeenFalse(UUID userId);
    Optional<Notification> findByIdAndUser_Id(Long id, UUID userId);
}
