package rs.recipes.projectrecipesbackend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import rs.recipes.projectrecipesbackend.domain.enums.Measurement;

import java.time.LocalDate;

/** Data for adding or changing an item in the user's ingredient list (US-10). Only the ingredient is required. */
public record PantryItemRequest(
        @NotNull(message = "Choose an ingredient.")
        Long ingredientId,

        @Size(max = 100, message = "Brand can have at most 100 characters.")
        String brand,

        @Positive(message = "Quantity must be greater than 0.")
        Double quantity,

        Measurement unit,

        LocalDate expiryDate) {}