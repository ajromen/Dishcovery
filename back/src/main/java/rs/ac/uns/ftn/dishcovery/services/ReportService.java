package rs.ac.uns.ftn.dishcovery.services;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.dishcovery.dto.report.*;
import rs.ac.uns.ftn.dishcovery.enums.*;
import rs.ac.uns.ftn.dishcovery.models.*;
import rs.ac.uns.ftn.dishcovery.repositories.*;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final RecipeInteractionRepository recipeInteractionRepository;
    private final ReviewCommentRepository commentRepository;
    private final ImageRepository imageRepository;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public List<ReportResponse> findMyReports(UUID currentUserId) {
        return reportRepository.findByAuthor_IdOrderByReportedDateDescIdDesc(currentUserId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ReportResponse create(CreateReportRequest request, UUID currentUserId) {
        int targets = (request.recipeId() != null ? 1 : 0) + (request.commentId() != null ? 1 : 0)
                + (request.imageId() != null ? 1 : 0);
        if (targets != 1) throw badRequest("Exactly one reported content ID is required");
        if (request.reportType() == null || request.reason() == null || request.reason().isBlank()
                || request.reason().length() > 2000) throw badRequest("Report type and a reason of up to 2000 characters are required");
        Report report = new Report();
        report.setReason(request.reason().trim());
        report.setReportType(request.reportType());
        report.setReviewStatus(ReviewStatus.NEW);
        report.setAuthor(userRepository.findById(currentUserId).orElseThrow(() -> notFound("User not found")));
        switch (request.reportType()) {
            case RECIPE -> {
                if (request.recipeId() == null) throw badRequest("Recipe ID is required");
                report.setReportedRecipe(recipeInteractionRepository.findById(request.recipeId())
                        .orElseThrow(() -> notFound("Recipe not found")));
            }
            case REVIEW_COMMENT -> {
                if (request.commentId() == null) throw badRequest("Comment ID is required");
                ReviewComment comment = commentRepository.findById(request.commentId())
                        .orElseThrow(() -> notFound("Comment not found"));
                if (comment.isDeleted()) throw notFound("Comment has been deleted");
                report.setReportedComment(comment);
            }
            case IMAGE -> {
                if (request.imageId() == null) throw badRequest("Image ID is required");
                report.setReportedImage(imageRepository.findById(request.imageId())
                        .orElseThrow(() -> notFound("Image not found")));
            }
            default -> throw badRequest("Unsupported report type");
        }
        Report savedReport = reportRepository.saveAndFlush(report);
        for (User user : userRepository.findAll()) {
            if (user.getRole() != UserRole.ADMIN) continue;

            Notification notification = new Notification();
            notification.setUser(user);
            notification.setContent("New report submitted (#" + savedReport.getId() + ").");
            notification.setTargetPath("/admin/reports");
            notificationService.createNotification(notification);
        }
        return toResponse(savedReport);
    }

    @Transactional
    public ReportResponse withdraw(Long reportId, UUID currentUserId) {
        Report report = findForUpdate(reportId);
        if (!report.getAuthor().getId().equals(currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only withdraw your own reports");
        }
        requireNew(report);
        report.setReviewStatus(ReviewStatus.WITHDRAWN);
        return toResponse(report);
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> findPendingReports() {
        return reportRepository.findByReviewStatusOrderByReportedDateAsc(ReviewStatus.NEW)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ReportResponse review(Long reportId, ReviewStatus decision) {
        if (decision != ReviewStatus.ACCEPTED && decision != ReviewStatus.REJECTED) {
            throw badRequest("Decision must be ACCEPTED or REJECTED");
        }
        Report report = findForUpdate(reportId);
        requireNew(report);
        report.setReviewStatus(decision);

        Notification notification = new Notification();
        notification.setUser(report.getAuthor());
        notification.setContent("Your report #" + report.getId() + " has been "
                + (decision == ReviewStatus.ACCEPTED ? "accepted." : "rejected."));
        notification.setTargetPath("/profile/reports");
        notificationService.createNotification(notification);

        return toResponse(report);
    }

    private Report findForUpdate(Long id) {
        return reportRepository.findForUpdate(id).orElseThrow(() -> notFound("Report not found"));
    }

    private void requireNew(Report report) {
        if (report.getReviewStatus() != ReviewStatus.NEW) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only new reports can be withdrawn or reviewed");
        }
    }

    private ReportResponse toResponse(Report report) {
        String target = report.getTargetId();
        UUID recipeId = report.getReportedRecipe() == null ? null : report.getReportedRecipe().getId();
        Long commentId = report.getReportedComment() == null ? null : report.getReportedComment().getId();
        UUID imageId = report.getReportedImage() == null ? null : report.getReportedImage().getId();
        boolean available = recipeId != null || imageId != null
                || (report.getReportedComment() != null && !report.getReportedComment().isDeleted())
                || report.getReportedUser() != null;
        if (target != null) {
            switch (report.getReportType()) {
                case RECIPE -> recipeId = UUID.fromString(target);
                case REVIEW_COMMENT -> commentId = Long.valueOf(target);
                case IMAGE -> imageId = UUID.fromString(target);
                default -> { }
            }
        }
        String label = report.getTargetLabel();
        if (label == null && report.getReportedRecipe() != null) label = report.getReportedRecipe().getName();
        if (label == null && report.getReportedComment() != null) label = report.getReportedComment().getText();
        UUID context = report.getContextRecipeId();
        if (context == null && report.getReportedComment() != null) context = report.getReportedComment().getRecipe().getId();
        return new ReportResponse(report.getId(), report.getReason(), report.getReportType(), report.getReviewStatus(),
                report.getReportedDate(), recipeId, commentId, imageId, report.getAuthor().getId(),
                report.getAuthor().getUsername(), label, context, available);
    }

    private ResponseStatusException notFound(String message) { return new ResponseStatusException(HttpStatus.NOT_FOUND, message); }
    private ResponseStatusException badRequest(String message) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }
}
