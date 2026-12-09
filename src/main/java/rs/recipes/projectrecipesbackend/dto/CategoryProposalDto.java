package rs.recipes.projectrecipesbackend.dto;

import rs.recipes.projectrecipesbackend.domain.enums.ProposalStatus;

import java.time.LocalDateTime;

/** Category proposal returned to the frontend (US-3.3). */
public record CategoryProposalDto(
        Long id,
        String proposerUsername,
        String itemName,
        String proposedCategoryName,
        String explanation,
        ProposalStatus status,
        String suggestedCategoryName,
        String adminResponse,
        LocalDateTime createdAt,
        LocalDateTime resolvedAt) {}
