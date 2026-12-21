package rs.recipes.projectrecipesbackend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.dto.ReportDto;
import rs.recipes.projectrecipesbackend.dto.ReportRequest;
import rs.recipes.projectrecipesbackend.service.ReportService;

import java.util.List;

/** Reporting inappropriate content (US-9). */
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
}
