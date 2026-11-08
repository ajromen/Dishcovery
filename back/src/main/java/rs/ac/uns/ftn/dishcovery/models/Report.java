package rs.ac.uns.ftn.dishcovery.models;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import rs.ac.uns.ftn.dishcovery.enums.ReportType;
import rs.ac.uns.ftn.dishcovery.enums.ReviewStatus;

import java.time.Instant;
import java.util.Objects;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "report")
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reported_instant")
    private Instant reportedDate;


    @Column(name = "reason", length = 2000)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "report_type", nullable = false, length = 32)
    private ReportType reportType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_status", nullable = false, length = 16)
    private ReviewStatus reviewStatus = ReviewStatus.NEW;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_recipe_id")
    private Recipe reportedRecipe;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_comment_id")
    private ReviewComment reportedComment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_user_id")
    private User reportedUser;

    @PrePersist
    private void onCreate() {
        reportedDate = Instant.now();
        validateTarget();
    }

    @PreUpdate
    private void onUpdate() {
        validateTarget();
    }

    private void validateTarget() {
        int set = (reportedRecipe != null ? 1 : 0)
                + (reportedComment != null ? 1 : 0)
                + (reportedUser != null ? 1 : 0);
        boolean matchesType = switch (reportType) {
            case RECIPE -> reportedRecipe != null;
            case REVIEW_COMMENT -> reportedComment != null;
            case USER -> reportedUser != null;
        };
        if (set != 1 || !matchesType) {
            throw new IllegalStateException("Report must have exactly one target matching its type");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Report other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
