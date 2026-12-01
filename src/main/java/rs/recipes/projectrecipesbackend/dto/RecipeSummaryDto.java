package rs.recipes.projectrecipesbackend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;

public record RecipeSummaryDto(
        Long id,
        String title,
        AuthorDto author,
        LookupDto mealType,
        LookupDto dishType,
        List<LookupDto> dietTypes,
        List<LookupDto> allergens,
        Integer servings,
        Integer prepTimeMinutes,
        String mainImageUrl,
        Double averageRating,
        long ratingCount,
        LocalDateTime createdAt,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        List<String> missingIngredients) {}