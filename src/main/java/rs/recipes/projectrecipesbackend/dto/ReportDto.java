package rs.recipes.projectrecipesbackend.dto;

import rs.recipes.projectrecipesbackend.domain.enums.ReportStatus;
import rs.recipes.projectrecipesbackend.domain.enums.ReportTargetType;

import java.time.LocalDateTime;

/** A report returned to the frontend (US-9). */
public record ReportDto(
        Long id,
        String reporterUsername,
        ReportTargetType targetType,
        Long targetId,
        /** Recipe title for reported recipes; empty for comments and images. */
        String targetTitle,
        String reason,
        ReportStatus status,
        String rejectionReason,
        LocalDateTime createdAt,
        LocalDateTime resolvedAt) {}
