package rs.recipes.projectrecipesbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LookupRequest(
        @NotBlank(message = "Name is required.")
        @Size(min = 2, max = 100, message = "Name must have between 2 and 100 characters.")
        String name
) {}
