package rs.recipes.projectrecipesbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Data a user sends when proposing a new ingredient category (US-3.3). */
public record CategoryProposalRequest(
        @NotBlank(message = "Ingredient name is required.")
        @Size(min = 2, max = 100, message = "Ingredient name must have 2 to 100 characters.")
        String itemName,

        @NotBlank(message = "Category name is required.")
        @Size(min = 2, max = 100, message = "Category name must have 2 to 100 characters.")
        String proposedCategoryName,

        @Size(max = 500, message = "Explanation can have at most 500 characters.")
        String explanation) {}
