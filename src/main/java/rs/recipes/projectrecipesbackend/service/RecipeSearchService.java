package rs.recipes.projectrecipesbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.recipes.projectrecipesbackend.domain.Recipe;
import rs.recipes.projectrecipesbackend.dto.PageDto;
import rs.recipes.projectrecipesbackend.dto.RecipeSearchFilter;
import rs.recipes.projectrecipesbackend.dto.RecipeSummaryDto;
import rs.recipes.projectrecipesbackend.repository.RecipeRepository;
import rs.recipes.projectrecipesbackend.repository.RecipeSpecifications;

import java.util.List;

/** Recipe search and filtering (functionality 6). */
@Service
@RequiredArgsConstructor
public class RecipeSearchService {

    private final RecipeRepository recipeRepository;
    private final RecipeSummaryMapper recipeSummaryMapper;

    /** Recipes that match the name and every selected filter; with nothing selected, all recipes. */
    @Transactional(readOnly = true)
    public PageDto<RecipeSummaryDto> search(RecipeSearchFilter filter, Pageable pageable) {
        Page<Recipe> page = recipeRepository.findAll(toSpecification(filter), pageable);
        List<RecipeSummaryDto> content = recipeSummaryMapper.toDtos(page.getContent());

        return new PageDto<>(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }

    /** Adds one condition for each filter the user filled in. */
    private Specification<Recipe> toSpecification(RecipeSearchFilter filter) {
        Specification<Recipe> spec = Specification.unrestricted();

        if (filter.name() != null && !filter.name().isBlank()) {
            spec = spec.and(RecipeSpecifications.titleContains(filter.name().trim()));
        }
        if (isSelected(filter.dishTypeIds())) {
            spec = spec.and(RecipeSpecifications.dishTypeIn(filter.dishTypeIds()));
        }
        if (isSelected(filter.mealTypeIds())) {
            spec = spec.and(RecipeSpecifications.mealTypeIn(filter.mealTypeIds()));
        }
        if (isSelected(filter.dietTypeIds())) {
            for (Long dietTypeId : filter.dietTypeIds()) {
                spec = spec.and(RecipeSpecifications.hasDietType(dietTypeId));
            }
        }
        if (isSelected(filter.preparationTypes())) {
            spec = spec.and(RecipeSpecifications.hasPreparationType(filter.preparationTypes()));
        }
        if (filter.minPrepTime() != null) {
            spec = spec.and(RecipeSpecifications.prepTimeAtLeast(filter.minPrepTime()));
        }
        if (filter.maxPrepTime() != null) {
            spec = spec.and(RecipeSpecifications.prepTimeAtMost(filter.maxPrepTime()));
        }
        if (isSelected(filter.excludedAllergenIds())) {
            spec = spec.and(RecipeSpecifications.withoutAllergens(filter.excludedAllergenIds()));
        }
        return spec;
    }

    private static boolean isSelected(List<?> values) {
        return values != null && !values.isEmpty();
    }
}