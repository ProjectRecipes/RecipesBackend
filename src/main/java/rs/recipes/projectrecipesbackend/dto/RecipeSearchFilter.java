package rs.recipes.projectrecipesbackend.dto;

import rs.recipes.projectrecipesbackend.domain.enums.PreparationType;

import java.util.List;

/**
 * Search text and filters from the URL, e.g.
 * ?name=pan&dishTypeIds=1,2&maxPrepTime=30&excludedAllergenIds=4
 * Every field is optional; an empty field means "do not filter by this".
 */
public record RecipeSearchFilter(
        String name,
        List<Long> dishTypeIds,
        List<Long> dietTypeIds,
        List<Long> mealTypeIds,
        List<PreparationType> preparationTypes,
        Integer minPrepTime,
        Integer maxPrepTime,
        List<Long> excludedAllergenIds) {}