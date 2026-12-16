package rs.recipes.projectrecipesbackend.dto;

import rs.recipes.projectrecipesbackend.domain.enums.Measurement;

import java.time.LocalDate;

/** An ingredient the user has (US-10). */
public record PantryItemDto(
        Long id,
        IngredientDto ingredient,
        String brand,
        Double quantity,
        Measurement unit,
        LocalDate expiryDate) {}