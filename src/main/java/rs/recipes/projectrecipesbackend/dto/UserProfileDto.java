package rs.recipes.projectrecipesbackend.dto;

public record UserProfileDto(
        Long id,
        String username,
        String profileImage,
        String region,
        String bio,
        long recipeCount) {}