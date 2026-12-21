package rs.recipes.projectrecipesbackend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.domain.enums.ReportStatus;
import rs.recipes.projectrecipesbackend.dto.ReportAcceptRequest;
import rs.recipes.projectrecipesbackend.dto.ReportDetailsDto;
import rs.recipes.projectrecipesbackend.dto.ReportDto;
import rs.recipes.projectrecipesbackend.dto.ReportRejectRequest;
import rs.recipes.projectrecipesbackend.dto.ReportRequest;
import rs.recipes.projectrecipesbackend.service.ReportService;

import java.util.List;

/** Reporting inappropriate content (US-9) and report management for the administrator (US-9.1). */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping("/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public ReportDto create(@AuthenticationPrincipal User currentUser,
                            @Valid @RequestBody ReportRequest request) {
        return reportService.create(currentUser, request);
    }

    @GetMapping("/reports/me")
    public List<ReportDto> getMine(@AuthenticationPrincipal User currentUser) {
        return reportService.getMine(currentUser.getId());
    }

    @PutMapping("/reports/{id}/withdraw")
    public ReportDto withdraw(@AuthenticationPrincipal User currentUser, @PathVariable Long id) {
        return reportService.withdraw(currentUser.getId(), id);
    }

    /** Example: /api/admin/reports?status=NEW, or ?status=ACCEPTED&status=REJECTED for processed ones. */
    @GetMapping("/admin/reports")
    public List<ReportDto> getAll(@RequestParam(required = false) List<ReportStatus> status) {
        return reportService.getAll(status);
    }

    @GetMapping("/admin/reports/{id}")
    public ReportDetailsDto getDetails(@PathVariable Long id) {
        return reportService.getDetails(id);
    }

    @PutMapping("/admin/reports/{id}/accept")
    public ReportDto accept(@PathVariable Long id, @RequestBody ReportAcceptRequest request) {
        return reportService.accept(id, request);
    }

    @PutMapping("/admin/reports/{id}/reject")
    public ReportDto reject(@PathVariable Long id, @Valid @RequestBody ReportRejectRequest request) {
        return reportService.reject(id, request);
    }
}
