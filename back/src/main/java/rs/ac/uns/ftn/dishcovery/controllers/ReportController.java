package rs.ac.uns.ftn.dishcovery.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;

import rs.ac.uns.ftn.dishcovery.dto.report.CreateReportRequest;
import rs.ac.uns.ftn.dishcovery.dto.report.ReportResponse;
import rs.ac.uns.ftn.dishcovery.services.CurrentUserService;
import rs.ac.uns.ftn.dishcovery.services.ReportService;

import java.security.Principal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService reportService;
    private final CurrentUserService currentUserService;

    public ReportController(ReportService reportService,CurrentUserService currentUserService){
        this.reportService=reportService;
        this.currentUserService=currentUserService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)

    public ReportResponse create(@Valid @RequestBody CreateReportRequest request,Principal principal){
        return reportService.create(request, currentUserService.requireUserId(principal));
    }


    @GetMapping("/mine")
    public List<ReportResponse>findMyReports(Principal principal){
        return reportService.findMyReports(currentUserService.requireUserId(principal));
    }

    @PatchMapping("/{reportId}/withdraw")
    public ReportResponse withdraw(@PathVariable Long reportId,Principal principal){
        return reportService.withdraw(reportId, currentUserService.requireUserId(principal));
    }
    
    
}
