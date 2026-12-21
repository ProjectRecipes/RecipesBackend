package rs.recipes.projectrecipesbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** When rejecting a report, the administrator must give a reason (US-9.1). */
public record ReportRejectRequest(
        @NotBlank(message = "Reason for rejection is required.")
        @Size(max = 500, message = "Reason can have at most 500 characters.")
        String rejectionReason) {}
