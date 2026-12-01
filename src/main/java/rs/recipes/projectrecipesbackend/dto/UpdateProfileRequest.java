package rs.recipes.projectrecipesbackend.dto;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Size(max = 100) String region,
        @Size(max = 500) String bio) {}