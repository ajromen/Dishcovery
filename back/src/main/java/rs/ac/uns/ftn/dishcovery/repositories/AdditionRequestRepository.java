package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.ac.uns.ftn.dishcovery.enums.ReviewStatus;
import rs.ac.uns.ftn.dishcovery.models.AdditionRequest;

import java.util.List;

public interface AdditionRequestRepository
        extends JpaRepository<AdditionRequest, Long> {

    @Query("""
        SELECT request
        FROM AdditionRequest request
        WHERE request.reviewStatus = :status
        ORDER BY request.requestedDate ASC
        """)
    List<AdditionRequest> findByStatusOrdered(
            @Param("status") ReviewStatus status
    );
}
