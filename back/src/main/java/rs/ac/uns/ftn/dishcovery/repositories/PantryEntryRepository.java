package rs.ac.uns.ftn.dishcovery.repositories;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import rs.ac.uns.ftn.dishcovery.models.Pantry;
import java.time.LocalDate;
import java.util.*;

public interface PantryEntryRepository extends JpaRepository<Pantry, Long> {
    @EntityGraph(attributePaths = {"ingredient", "unit"})
    List<Pantry> findByUser_Id(UUID userId, Sort sort);
    Optional<Pantry> findByIdAndUser_Id(Long id, UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Pantry p WHERE p.id = :id")
    Optional<Pantry> findForReminder(@Param("id") Long id);

    @Query("""
        SELECT p.id FROM Pantry p
        WHERE p.expiryDate BETWEEN :today AND :limit
        AND (p.quantity IS NULL OR p.quantity > 0)
        ORDER BY p.id
        """)
    List<Long> findReminderCandidates(@Param("today") LocalDate today, @Param("limit") LocalDate limit);
}
