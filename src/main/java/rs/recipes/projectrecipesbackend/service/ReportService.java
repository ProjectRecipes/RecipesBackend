package rs.recipes.projectrecipesbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.recipes.projectrecipesbackend.domain.Recipe;
import rs.recipes.projectrecipesbackend.domain.Report;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.domain.enums.NotificationTargetType;
import rs.recipes.projectrecipesbackend.domain.enums.NotificationType;
import rs.recipes.projectrecipesbackend.domain.enums.ReportStatus;
import rs.recipes.projectrecipesbackend.domain.enums.ReportTargetType;
import rs.recipes.projectrecipesbackend.dto.ReportDto;
import rs.recipes.projectrecipesbackend.dto.ReportRequest;
import rs.recipes.projectrecipesbackend.repository.CommentRepository;
import rs.recipes.projectrecipesbackend.repository.ImageRepository;
import rs.recipes.projectrecipesbackend.repository.RecipeRepository;
import rs.recipes.projectrecipesbackend.repository.ReportRepository;

import java.time.LocalDateTime;
import java.util.List;

/** Users report inappropriate recipes, comments and images (functionality 9). */
@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final RecipeRepository recipeRepository;
    private final CommentRepository commentRepository;
    private final ImageRepository imageRepository;
    private final NotificationService notificationService;

    @Transactional
    public ReportDto create(User reporter, ReportRequest request) {
        if (!targetExists(request.targetType(), request.targetId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "The reported content does not exist.");
        }
        if (reportRepository.existsByReporterIdAndTargetTypeAndTargetIdAndStatus(
                reporter.getId(), request.targetType(), request.targetId(), ReportStatus.NEW)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "You already reported this and the report is waiting for review.");
        }

        Report report = new Report();
        report.setReporter(reporter);
        report.setTargetType(request.targetType());
        report.setTargetId(request.targetId());
        report.setReason(request.reason().trim());
        Report saved = reportRepository.save(report);

        notificationService.notifyAdmins(NotificationType.REPORT_CREATED,
                reporter.getUsername() + " reported " + describeTarget(saved) + ".",
                NotificationTargetType.REPORT, saved.getId());
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<ReportDto> getMine(Long reporterId) {
        return reportRepository.findByReporterIdOrderByCreatedAtDesc(reporterId).stream()
                .map(this::toDto)
                .toList();
    }

    /** A report can be withdrawn only while the administrator has not decided on it. */
    @Transactional
    public ReportDto withdraw(Long reporterId, Long id) {
        Report report = reportRepository.findByIdAndReporterId(id, reporterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found."));
        if (report.getStatus() != ReportStatus.NEW) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only reports that are not reviewed yet can be withdrawn.");
        }
        report.setStatus(ReportStatus.WITHDRAWN);
        report.setResolvedAt(LocalDateTime.now());
        return toDto(report);
    }

    private boolean targetExists(ReportTargetType type, Long id) {
        return switch (type) {
            case RECIPE -> recipeRepository.existsById(id);
            case COMMENT -> commentRepository.existsById(id);
            case IMAGE -> imageRepository.existsById(id);
        };
    }

    /** Recipe title for recipes; comments and images have no title. */
    private String targetTitle(Report report) {
        if (report.getTargetType() != ReportTargetType.RECIPE) {
            return null;
        }
        return recipeRepository.findById(report.getTargetId()).map(Recipe::getTitle).orElse(null);
    }

    private String describeTarget(Report report) {
        return switch (report.getTargetType()) {
            case RECIPE -> "the recipe \"" + targetTitle(report) + "\"";
            case COMMENT -> "a comment";
            case IMAGE -> "an image";
        };
    }

    private ReportDto toDto(Report report) {
        return new ReportDto(
                report.getId(),
                report.getReporter().getUsername(),
                report.getTargetType(),
                report.getTargetId(),
                targetTitle(report),
                report.getReason(),
                report.getStatus(),
                report.getRejectionReason(),
                report.getCreatedAt(),
                report.getResolvedAt());
    }
}
