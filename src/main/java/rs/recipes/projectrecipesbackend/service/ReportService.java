package rs.recipes.projectrecipesbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import rs.recipes.projectrecipesbackend.domain.Comment;
import rs.recipes.projectrecipesbackend.domain.Image;
import rs.recipes.projectrecipesbackend.domain.Recipe;
import rs.recipes.projectrecipesbackend.domain.Report;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.domain.enums.NotificationTargetType;
import rs.recipes.projectrecipesbackend.domain.enums.NotificationType;
import rs.recipes.projectrecipesbackend.domain.enums.ReportStatus;
import rs.recipes.projectrecipesbackend.domain.enums.ReportTargetType;
import rs.recipes.projectrecipesbackend.dto.ReportAcceptRequest;
import rs.recipes.projectrecipesbackend.dto.ReportDetailsDto;
import rs.recipes.projectrecipesbackend.dto.ReportDto;
import rs.recipes.projectrecipesbackend.dto.ReportRejectRequest;
import rs.recipes.projectrecipesbackend.dto.ReportRequest;
import rs.recipes.projectrecipesbackend.dto.ReportedContentDto;
import rs.recipes.projectrecipesbackend.repository.CommentRepository;
import rs.recipes.projectrecipesbackend.repository.ImageRepository;
import rs.recipes.projectrecipesbackend.repository.RecipeRepository;
import rs.recipes.projectrecipesbackend.repository.ReportRepository;

import java.time.LocalDateTime;
import java.util.List;

/** Users report inappropriate recipes, comments and images (functionality 9); the administrator reviews the reports (9.1). */
@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final RecipeRepository recipeRepository;
    private final CommentRepository commentRepository;
    private final ImageRepository imageRepository;
    private final NotificationService notificationService;
    private final ReportedContentRemover contentRemover;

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

    /** All reports, or only those with the given statuses (e.g. NEW for active ones). */
    @Transactional(readOnly = true)
    public List<ReportDto> getAll(List<ReportStatus> statuses) {
        List<Report> reports = statuses == null || statuses.isEmpty()
                ? reportRepository.findAllByOrderByCreatedAtDesc()
                : reportRepository.findByStatusInOrderByCreatedAtDesc(statuses);
        return reports.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ReportDetailsDto getDetails(Long id) {
        Report report = findOrThrow(id);
        return new ReportDetailsDto(toDto(report), contentPreview(report));
    }

    /**
     * Accepts the report. When the content is removed, other new reports of the same content
     * are accepted too, because there is nothing left to review.
     */
    @Transactional
    public ReportDto accept(Long id, ReportAcceptRequest request) {
        Report report = findNewOrThrow(id);
        String target = describeTarget(report);

        if (request.removeContent()) {
            List<Report> sameContent = reportRepository.findByTargetTypeAndTargetIdAndStatus(
                    report.getTargetType(), report.getTargetId(), ReportStatus.NEW);
            contentRemover.remove(report.getTargetType(), report.getTargetId());
            for (Report other : sameContent) {
                resolve(other, ReportStatus.ACCEPTED, null,
                        "Your report of " + target + " was accepted and the content was removed.");
            }
            return toDto(report);
        }
        resolve(report, ReportStatus.ACCEPTED, null, "Your report of " + target + " was accepted.");
        return toDto(report);
    }

    @Transactional
    public ReportDto reject(Long id, ReportRejectRequest request) {
        Report report = findNewOrThrow(id);
        String reason = request.rejectionReason().trim();
        resolve(report, ReportStatus.REJECTED, reason,
                "Your report of " + describeTarget(report) + " was rejected: " + reason);
        return toDto(report);
    }

    private void resolve(Report report, ReportStatus status, String rejectionReason, String message) {
        report.setStatus(status);
        report.setRejectionReason(rejectionReason);
        report.setResolvedAt(LocalDateTime.now());
        notificationService.notify(report.getReporter(), NotificationType.REPORT_RESOLVED, message,
                NotificationTargetType.REPORT, report.getId());
    }

    private Report findOrThrow(Long id) {
        return reportRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found."));
    }

    /** The administrator decides only on reports that are new (not withdrawn or already reviewed). */
    private Report findNewOrThrow(Long id) {
        Report report = findOrThrow(id);
        if (report.getStatus() != ReportStatus.NEW) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This report was already reviewed or withdrawn.");
        }
        return report;
    }

    private ReportedContentDto contentPreview(Report report) {
        Long id = report.getTargetId();
        return switch (report.getTargetType()) {
            case RECIPE -> recipeRepository.findById(id)
                    .map(r -> new ReportedContentDto(true, r.getTitle(), null, r.getAuthor().getUsername(),
                            imageUrl(r.getMainImage()), r.getId()))
                    .orElse(ReportedContentDto.removed());
            case COMMENT -> commentRepository.findById(id)
                    .map(this::commentPreview)
                    .orElse(ReportedContentDto.removed());
            case IMAGE -> imageRepository.findById(id)
                    .map(i -> new ReportedContentDto(true, null, null,
                            i.getUploadedBy() != null ? i.getUploadedBy().getUsername() : null, imageUrl(i), null))
                    .orElse(ReportedContentDto.removed());
        };
    }

    private ReportedContentDto commentPreview(Comment comment) {
        Recipe recipe = comment.getRecipe();
        return new ReportedContentDto(true, recipe.getTitle(), comment.getText(),
                comment.getAuthor().getUsername(), null, recipe.getId());
    }

    private String imageUrl(Image image) {
        if (image == null) {
            return null;
        }
        return ServletUriComponentsBuilder.fromCurrentContextPath().path(image.getPath()).toUriString();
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
