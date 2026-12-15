package rs.ac.uns.ftn.dishcovery.controllers;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import rs.ac.uns.ftn.dishcovery.dto.report.ReportResponse;
import rs.ac.uns.ftn.dishcovery.dto.report.ReviewReportRequest;
import rs.ac.uns.ftn.dishcovery.services.ReportService;

@RestController
@RequestMapping("/api/admin/reports")
@PreAuthorize("hasRole('ADMIN')")
public class AdminReportController {
    private final ReportService reportService;

    public AdminReportController(ReportService reportService){
        this.reportService=reportService;
    }

    @GetMapping
    public List<ReportResponse> findPendingReports(){
        return reportService.findPendingReports();
    }

    @PatchMapping("/{reportId}/review")
    public ReportResponse review(
            @PathVariable Long reportId,
            @Valid @RequestBody ReviewReportRequest request
    ) {
        return reportService.review(reportId, request.decision());
    }


    
}
