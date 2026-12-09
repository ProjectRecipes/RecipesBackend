package rs.recipes.projectrecipesbackend.dto;

import jakarta.validation.constraints.Size;

/** Administrator's decision on a category proposal (US-3.3). categoryId is used only when suggesting an alternative. */
public record CategoryProposalDecisionRequest(
        @Size(max = 500, message = "Response can have at most 500 characters.")
        String adminResponse,

        Long categoryId) {}
