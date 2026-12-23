package rs.ac.uns.ftn.dishcovery.repositories;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.uns.ftn.dishcovery.models.ShoppingList;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShoppingListRepository extends JpaRepository<ShoppingList, Long> {

    List<ShoppingList> findByUser_IdOrderByCreationTimeDescIdDesc(UUID userId);

    Optional<ShoppingList> findByIdAndUser_Id(Long id, UUID userId);

    @Query("""
            SELECT s FROM ShoppingList s
            WHERE s.user.id = :userId AND COALESCE(s.archived, false) = :archived
            ORDER BY s.creationTime DESC, s.id DESC
            """)
    List<ShoppingList> findOwnedByArchived(@Param("userId") UUID userId, @Param("archived") boolean archived);

    @Query("""
            SELECT s.id FROM ShoppingList s
            WHERE COALESCE(s.archived, false) = false AND s.reminderSent = false
            AND s.shoppingDate IS NOT NULL AND s.shoppingTime IS NOT NULL
            AND (s.shoppingDate < :today OR (s.shoppingDate = :today AND s.shoppingTime <= :now))
            ORDER BY s.id
            """)
    List<Long> findDueReminderIds(@Param("today") LocalDate today, @Param("now") LocalTime now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ShoppingList s WHERE s.id = :id")
    Optional<ShoppingList> findForReminder(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ShoppingList s WHERE s.id = :id AND s.user.id = :userId")
    Optional<ShoppingList> findOwnedForUpdate(@Param("id") Long id, @Param("userId") UUID userId);
}
