package rs.recipes.projectrecipesbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import rs.recipes.projectrecipesbackend.domain.enums.ReportTargetType;

/** Data a user sends when reporting a recipe, comment or image (US-9). */
public record ReportRequest(
        @NotNull(message = "Choose what you are reporting.")
        ReportTargetType targetType,

        @NotNull(message = "Choose what you are reporting.")
        Long targetId,

        @NotBlank(message = "Reason is required.")
        @Size(min = 5, max = 500, message = "Reason must have 5 to 500 characters.")
        String reason) {}
