package rs.recipes.projectrecipesbackend.dto;

import rs.recipes.projectrecipesbackend.domain.enums.NotificationTargetType;
import rs.recipes.projectrecipesbackend.domain.enums.NotificationType;

import java.time.LocalDateTime;

/** Notification returned to the frontend; targetType and targetId tell which content it leads to (US-14). */
public record NotificationDto(
        Long id,
        NotificationType type,
        String message,
        boolean read,
        NotificationTargetType targetType,
        Long targetId,
        LocalDateTime createdAt) {}
