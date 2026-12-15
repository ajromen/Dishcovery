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
    @JoinColumn(name = "reported_image_id")
    private Image reportedImage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_user_id")
    private User reportedUser;

    @Column(name = "target_id", length = 36)
    private String targetId;

    @Column(name = "target_label", length = 256)
    private String targetLabel;

    @Column(name = "context_recipe_id")
    private java.util.UUID contextRecipeId;

    // Keep a reference in report history even if the original content is later removed.
    public void captureTarget() {
        if (targetId != null) return;
        if (reportedRecipe != null) {
            targetId = reportedRecipe.getId().toString();
            targetLabel = reportedRecipe.getName();
            contextRecipeId = reportedRecipe.getId();
        } else if (reportedComment != null) {
            targetId = reportedComment.getId().toString();
            targetLabel = reportedComment.getText();
            contextRecipeId = reportedComment.getRecipe().getId();
        } else if (reportedImage != null) {
            targetId = reportedImage.getId().toString();
            targetLabel = reportedImage.getFileName();
        } else if (reportedUser != null) {
            targetId = reportedUser.getId().toString();
            targetLabel = reportedUser.getUsername();
        }
        if (targetLabel != null && targetLabel.length() > 256) targetLabel = targetLabel.substring(0, 256);
    }

    @PrePersist
    private void onCreate() {
        reportedDate = Instant.now();
        captureTarget();
        validateTarget();
    }

    @PreUpdate
    private void onUpdate() {
        captureTarget();
        validateTarget();
    }

    private void validateTarget() {
        int set = (reportedRecipe != null ? 1 : 0)
                + (reportedComment != null ? 1 : 0)
                + (reportedImage != null ? 1 : 0)
                + (reportedUser != null ? 1 : 0);
        boolean matchesType = reportType != null && switch (reportType) {
            case RECIPE -> reportedRecipe != null;
            case REVIEW_COMMENT -> reportedComment != null;
            case IMAGE -> reportedImage != null;
            case USER -> reportedUser != null;
        };
        if (reportType == null || set > 1 || (set == 1 && !matchesType) || (set == 0 && targetId == null)) {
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
