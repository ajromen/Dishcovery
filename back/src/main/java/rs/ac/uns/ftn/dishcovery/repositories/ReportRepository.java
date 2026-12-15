package rs.ac.uns.ftn.dishcovery.repositories;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import rs.ac.uns.ftn.dishcovery.enums.ReviewStatus;
import rs.ac.uns.ftn.dishcovery.models.Report;
import java.util.*;

public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByAuthor_IdOrderByReportedDateDescIdDesc(UUID id);
    List<Report> findByReviewStatusOrderByReportedDateAsc(ReviewStatus reviewStatus);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Report r WHERE r.id = :id")
    Optional<Report> findForUpdate(@Param("id") Long id);

    List<Report> findByReportedImage_Id(UUID id);
    List<Report> findByReportedRecipe_Id(UUID id);
    List<Report> findByReportedComment_Recipe_Id(UUID recipeId);
}
