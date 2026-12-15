package rs.ac.uns.ftn.dishcovery.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.ac.uns.ftn.dishcovery.repositories.ReportRepository;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ReportContentService {
    private final ReportRepository reports;

    public void beforeImageDeletion(UUID imageId) {
        reports.findByReportedImage_Id(imageId).forEach(report -> {
            report.captureTarget();
            report.setReportedImage(null);
        });
        reports.flush();
    }

    public void beforeRecipeDeletion(UUID recipeId) {
        reports.findByReportedRecipe_Id(recipeId).forEach(report -> {
            report.captureTarget();
            report.setReportedRecipe(null);
        });
        reports.findByReportedComment_Recipe_Id(recipeId).forEach(report -> {
            report.captureTarget();
            report.setReportedComment(null);
        });
        reports.flush();
    }
}
