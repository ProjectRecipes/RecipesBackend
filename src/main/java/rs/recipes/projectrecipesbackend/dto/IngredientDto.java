package rs.recipes.projectrecipesbackend.dto;

import rs.recipes.projectrecipesbackend.domain.enums.Measurement;

/** An ingredient from the predefined list (US-10). */
public record IngredientDto(
        Long id,
        String name,
        String category,
        Measurement unit,
        String brand) {}